package edu.mlia.androidbank

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private var repository: BankRepository = RestBank(false)
    private lateinit var status: TextView
    private lateinit var adapter: AccountAdapter
    private lateinit var add: ExtendedFloatingActionButton
    private lateinit var reload: MaterialButton
    private var action: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24) }
        root.addView(TextView(this).apply { text = "Comptes bancaires"; textSize = 25f })
        val modes = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        for ((index, label) in listOf("JSON", "XML", "SOAP").withIndex()) {
            modes.addView(RadioButton(this).apply { id = index + 1; text = label })
        }
        modes.check(1)
        root.addView(modes)
        status = TextView(this).apply { contentDescription = "État de la liste" }
        root.addView(status)
        reload = MaterialButton(this).apply { text = "Actualiser"; setOnClickListener { refresh() } }
        root.addView(reload)
        adapter = AccountAdapter(::edit, ::confirmDelete)
        val list = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        add = ExtendedFloatingActionButton(this).apply { text = "Ajouter un compte"; setOnClickListener { edit(null) } }
        root.addView(add)
        setContentView(root)

        modes.setOnCheckedChangeListener { _, option ->
            repository = when (option) { 2 -> RestBank(true); 3 -> SoapBank(); else -> RestBank(false) }
            adapter.replace(emptyList(), repository.canEdit)
            refresh()
        }
        refresh()
    }

    private fun refresh(work: suspend (BankRepository) -> Unit = {}) {
        action?.cancel()
        val current = repository
        action = lifecycleScope.launch {
            add.isEnabled = false
            reload.isEnabled = false
            status.text = "Chargement…"
            try {
                work(current)
                val accounts = current.list()
                adapter.replace(accounts, current.canEdit)
                status.text = if (accounts.isEmpty()) "Aucun compte." else "${accounts.size} compte(s)"
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                status.text = failure.localizedMessage ?: "Erreur réseau."
            } finally {
                if (current === repository) {
                    add.isEnabled = true
                    reload.isEnabled = true
                }
            }
        }
    }

    private fun edit(account: Account?) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 16, 32, 8) }
        val amount = EditText(this).apply {
            hint = "Solde"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            account?.let { setText(it.solde.toString()) }
        }
        val date = EditText(this).apply { hint = "Date AAAA-MM-JJ"; setText(account?.dateCreation ?: LocalDate.now().toString()) }
        val type = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, TypeCompte.entries.map { it.name })
            setSelection(account?.type?.ordinal ?: 0)
        }
        box.addView(amount)
        if (repository.canEdit) box.addView(date)
        box.addView(type)
        val dialog = MaterialAlertDialogBuilder(this).setTitle(if (account == null) "Nouveau compte" else "Modifier le compte")
            .setView(box).setNegativeButton("Annuler", null).setPositiveButton("Enregistrer", null).show()
        dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val number = amount.text.toString().replace(',', '.').toDoubleOrNull()
            if (number == null || !number.isFinite() || number < 0) {
                amount.error = "Solde invalide"
                return@setOnClickListener
            }
            val day = runCatching { LocalDate.parse(date.text.toString()) }.getOrNull()
            if (day == null) {
                date.error = "Date invalide"
                return@setOnClickListener
            }
            val value = Account(account?.id, number, day.toString(), TypeCompte.entries[type.selectedItemPosition])
            dialog.dismiss()
            refresh { if (account == null) it.create(value) else it.update(value) }
        }
    }

    private fun confirmDelete(account: Account) {
        val id = account.id ?: return
        MaterialAlertDialogBuilder(this).setTitle("Supprimer le compte $id ?")
            .setNegativeButton("Annuler", null).setPositiveButton("Supprimer") { _, _ ->
                refresh { it.delete(id) }
            }.show()
    }
}

private class AccountAdapter(
    private val edit: (Account) -> Unit,
    private val delete: (Account) -> Unit,
) : RecyclerView.Adapter<AccountAdapter.Row>() {
    private var items = emptyList<Account>()
    private var editable = true

    fun replace(data: List<Account>, editEnabled: Boolean) {
        items = data
        editable = editEnabled
        notifyDataSetChanged()
    }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): Row {
        val ctx = parent.context
        val root = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 16, 12, 16) }
        val title = TextView(ctx).apply { textSize = 17f }
        val chip = Chip(ctx)
        val controls = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val edit = MaterialButton(ctx).apply { text = "Modifier" }
        val delete = MaterialButton(ctx).apply { text = "Supprimer" }
        controls.addView(edit)
        controls.addView(delete)
        root.addView(title)
        root.addView(chip)
        root.addView(controls)
        return Row(root, title, chip, edit, delete)
    }

    override fun onBindViewHolder(row: Row, position: Int) {
        val account = items[position]
        row.title.text = "Compte ${account.id} · ${account.solde} · ${account.dateCreation}"
        row.type.text = account.type.name
        row.edit.visibility = if (editable) View.VISIBLE else View.GONE
        row.edit.setOnClickListener { edit(account) }
        row.delete.setOnClickListener { delete(account) }
    }

    class Row(root: View, val title: TextView, val type: Chip, val edit: MaterialButton,
              val delete: MaterialButton) : RecyclerView.ViewHolder(root)
}
