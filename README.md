# tracelink

> La passerelle Java entre vos traces GPS et l'API TraceGPS.

**tracelink** est une bibliothèque Java qui relie une application cliente (poste de travail ou Android) aux services web **TraceGPS**.
Elle permet de gérer des utilisateurs, d'enregistrer et de consulter des parcours, et d'importer des traces depuis des fichiers **GPX**, **TCX** et **PWX**.

Le nom vient des deux idées au cœur du projet :
- **trace** : les parcours GPS, faits de points de passage horodatés ;
- **link** : les *passerelles* (`Passerelle*`) qui font le lien entre le code Java et les données (services web XML ou fichiers).

---

## Fonctionnalités

### Modèle métier (`tracelink.classes`)

| Classe | Rôle |
|---|---|
| `Point` | Point géographique (latitude, longitude, altitude) et calcul de distance entre deux points (en km) |
| `PointDeTrace` | Hérite de `Point` : id de trace, heure de passage, rythme cardiaque, temps et distance cumulés, vitesse instantanée |
| `Trace` | Collection de `PointDeTrace` : distance totale, durée, vitesse moyenne, dénivelés positif et négatif, centre de la trace, lissage de l'altitude |
| `Utilisateur` | Pseudo, mot de passe hashé (SHA-1), mail, téléphone, niveau, nombre de traces… |
| `Outils` | Outils pour les nombres, les dates (formats FR et US), les chaînes et le hash SHA-1 |

### Passerelle vers les services web (`PasserelleServicesWebXML`)

Elle appelle l'API TraceGPS et lit les réponses XML avec JAXP, inclus dans le JDK et le SDK Android.

| Domaine | Services |
|---|---|
| Compte | `connecter`, `creerUnUtilisateur`, `supprimerUnUtilisateur`, `changerDeMdp`, `demanderMdp`, `getTousLesUtilisateurs` |
| Autorisations | `demanderUneAutorisation`, `retirerUneAutorisation`, `getLesUtilisateursQueJautorise`, `getLesUtilisateursQuiMautorisent` |
| Parcours | `demarrerEnregistrementParcours`, `envoyerPosition`, `arreterEnregistrementParcours`, `getUnParcoursEtSesPoints`, `getLesParcoursDunUtilisateur`, `supprimerUnParcours` |

### Passerelles vers les fichiers (`PasserelleFichierXML`)

Elles lisent un fichier de trace pour remplir un objet `Trace` :

| Format | Classe |
|---|---|
| GPX | `PasserelleGPX` |
| TCX | `PasserelleTCX` |
| PWX | `PasserellePWX` |

---

## Structure du projet

```
src/tracelink/
├── classes/          # Modèle métier, outils et passerelles
├── testsunitaires/   # Tests JUnit 4 (Point, PointDeTrace, Trace, Utilisateur, services web)
└── testsvisuels/     # Programmes main() pour vérifier les résultats à l'écran
```

---

## Configuration

L'adresse de l'API se règle dans `PasserelleServicesWebXML.java` :

```java
// Hébergeur distant
//private static String _adresseHebergeur = "http://sio.lyceedelasalle.fr/tracegps/api/";
// Poste de développement
private static String _adresseHebergeur = "http://127.0.0.1/ws-php-cartron/tracegps/api/";
```

---

## Exemples

### Se connecter à l'API

```java
String msg = PasserelleServicesWebXML.connecter("pseudo", Outils.sha1("motdepasse"));
System.out.println(msg);
```

### Importer une trace depuis un fichier

```java
Trace laTrace = new Trace();
PasserelleFichierXML laPasserelle = new PasserelleGPX(); // ou PasserelleTCX / PasserellePWX

String msg = laPasserelle.getUneTrace("fit-20161203T102115.gpx", laTrace);
if (msg.equals("")) {
    System.out.println(laTrace.toString());
}
```

---

## Tests

- **Tests unitaires** (`src/tracelink/testsunitaires`) : à lancer avec **JUnit 4**.
  Ils n'ont pas besoin de l'API TraceGPS : les tests des services web démarrent une fausse API locale
  (`FausseApiTraceGPS`) qui renvoie des réponses XML préparées dans chaque test, et vérifient au passage
  les paramètres envoyés par la passerelle.
- **Tests visuels** (`src/tracelink/testsvisuels`) : classes avec un `main()`, à exécuter directement.
  Les fichiers de données (`.gpx`, `.tcx`, `.pwx`) doivent se trouver dans le dossier d'exécution.
  Les tests des services web demandent une API TraceGPS joignable à l'adresse configurée.

---

## Prérequis

- JDK 8 ou plus
- JUnit 4 (pour les tests unitaires)
- Une instance de l'API TraceGPS (pour les services web)
