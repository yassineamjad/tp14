# TP 14 : Client Soap Android Kotlin avec KSOAP

- REST JSON/XML — Le sélecteur change le convertisseur Retrofit. La liste RecyclerView prend en charge consultation, ajout, édition et suppression.
- SOAP Kotlin — Le mode SOAP utilise ksoap2-android pour consulter, créer et supprimer les comptes via le service du TP 13.

Avec Android SDK 35, Java 21 et Gradle 8.13, lancez `./gradlew assembleDebug`. Démarrez [le serveur REST](https://github.com/yassineamjad/tp8) sur 8080 et [le serveur SOAP](https://github.com/yassineamjad/tp13) sur 18066 (`--server.port=18066`). Installez l’APK `app/build/outputs/apk/debug/app-debug.apk` sur l’émulateur Android. Les URL sont configurables avec `-PrestUrl=...` et `-PsoapUrl=...`.

Le trafic HTTP de développement est limité aux alias de boucle locale. Le mode SOAP suit le contrat BanqueWS et n’affiche pas d’action d’édition.
