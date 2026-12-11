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

### Passerelles vers les services web (`PasserelleServicesWebXML*`)

Elles appellent l'API TraceGPS et lisent les réponses XML avec JAXP, inclus dans le JDK et le SDK Android.

Le projet contient quatre passerelles qui proposent les mêmes services. Chacune vise sa propre instance de l'API :

| Classe | Adresse par défaut |
|---|---|
| `PasserelleServicesWebXML` (passerelle de base) | `http://127.0.0.1/ws-php-cartron/tracegps/api/` |
| `PasserelleServicesWebXMLCorentin` | `http://127.0.0.1/ws-php-couasnon/tracegps/api/` |
| `PasserelleServicesWebXMLGuillaume` | `http://127.0.0.1/ws-php-onfray/tracegps/api/` |
| `PasserelleServicesWebXMLYvan` | `http://127.0.0.1/ws-php-fortounatto/tracegps/api/` |

Services disponibles :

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
├── testsunitaires/   # Tests JUnit 4 du modèle et des quatre passerelles, avec une fausse API
└── testsvisuels/     # Programmes main() pour vérifier les résultats à l'écran
```

---

## Configuration

L'adresse par défaut de l'API se règle dans chaque passerelle (par exemple `PasserelleServicesWebXML.java`) :

```java
// Hébergeur distant
//private static String _adresseHebergeur = "http://sio.lyceedelasalle.fr/tracegps/api/";
// Poste de développement
private static String _adresseHebergeur = "http://127.0.0.1/ws-php-cartron/tracegps/api/";
```

Elle peut aussi être changée pendant l'exécution, sans modifier le code :

```java
PasserelleServicesWebXML.setAdresseHebergeur("http://sio.lyceedelasalle.fr/tracegps/api/");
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

### Tests unitaires (`src/tracelink/testsunitaires`)

À lancer avec **JUnit 4**. Ils **n'ont pas besoin de l'API TraceGPS** ni d'accès réseau : **111 tests**, tous au vert.

| Classe de test | Ce qui est testé | Tests |
|---|---|---|
| `PointTest` | `Point` : accesseurs, distance entre deux points, `toString` | 9 |
| `PointDeTraceTest` | `PointDeTrace` : accesseurs, temps et distance cumulés, vitesse, `toString` | 12 |
| `TraceTest` | `Trace` : ajout de points, distance, durée, dénivelés, vitesse moyenne, centre, `toString` | 14 |
| `UtilisateurTest` | `Utilisateur` : accesseurs, correction du numéro de téléphone, `toString` | 19 |
| `PasserelleServiceWebXMLTest` | Passerelle de base : tous les services web | 12 |
| `PasserelleServiceWebXMLTestCorentin` | Passerelle de Corentin : tous les services web | 15 |
| `PasserelleServiceWebXMLTestGuillaume` | Passerelle de Guillaume : tous les services web | 15 |
| `PasserelleServiceWebXMLTestYvan` | Passerelle d'Yvan : tous les services web | 15 |

#### La fausse API (`FausseApiTraceGPS`)

Les tests des passerelles démarrent un petit serveur HTTP local (celui fourni avec le JDK), qui joue le rôle de l'API TraceGPS. Chaque test prépare les réponses dont il a besoin, puis appelle la passerelle :

```java
api.quand("Connecter", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadmin")).repond("Administrateur authentifié.");
assertEquals("Administrateur authentifié.", PasserelleServicesWebXML.connecter("admin", Outils.sha1("mdpadmin")));
```

- **Paramètres** : une réponse n'est renvoyée que si le service **et tous les paramètres** indiqués correspondent à la requête. Les tests vérifient donc aussi l'URL construite par la passerelle.
- **Diagnostic** : si aucune réponse ne correspond, la fausse API renvoie un message qui décrit la requête reçue. L'échec du test montre alors ce que la passerelle a vraiment envoyé.
- **Données** : pour les services qui renvoient des données (utilisateurs, traces, points), le contenu de la balise `<donnees>` se passe en second argument de `repond(...)`. Les tests vérifient ensuite les objets remplis par la passerelle, dates comprises.
- **Adresse** : chaque classe de test fait pointer sa passerelle vers la fausse API avec `setAdresseHebergeur(...)`, puis remet l'adresse d'origine à la fin.

Ces tests vérifient le comportement des passerelles, pas celui de l'API PHP : les réponses préparées reprennent les messages attendus de l'API réelle.

#### Lancer les tests en ligne de commande

Depuis la racine du projet, avec `junit-4.13.2.jar` et `hamcrest-core-1.3.jar` dans un dossier `lib/` :

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin:lib/*" org.junit.runner.JUnitCore tracelink.testsunitaires.PasserelleServiceWebXMLTest
```

Sous Windows, remplacer `:` par `;` dans le classpath. Dans Eclipse ou IntelliJ, un clic droit sur `testsunitaires` puis *Run As → JUnit Test* lance toutes les classes.

### Tests visuels (`src/tracelink/testsvisuels`)

Ce sont des classes avec un `main()`, à exécuter directement :
- les fichiers de données (`.gpx`, `.tcx`, `.pwx`) doivent se trouver dans le dossier d'exécution ;
- les tests des services web demandent une API TraceGPS joignable à l'adresse configurée.

---

## Prérequis

- JDK 25 ou plus
- JUnit 4 et Hamcrest Core 1.3 (pour les tests unitaires)
- Une instance de l'API TraceGPS (pour utiliser les services web et pour les tests visuels ; inutile pour les tests unitaires)

## Mises à jour de Java

Le workflow `.github/workflows/migration-java.yml` vérifie chaque lundi si une nouvelle version de Java (JDK Eclipse Temurin) est sortie :

- **version majeure** : une version à la fois, avec mise à jour de `.java-version` et de la mention « JDK N ou plus » de ce README ;
- **correctif** : mise à jour de `.java-version`.

Le bot ne réécrit pas le code (pas de recettes OpenRewrite) : la bibliothèque doit rester utilisable sous Android, qui n'a pas les API récentes du JDK. Il compile le projet avec `javac --release N` et lance tous les tests unitaires. Si tout passe, il fusionne sa pull request et cherche aussitôt la version suivante ; sinon, il laisse la pull request en brouillon. Il peut aussi être lancé à la main depuis l'onglet **Actions**.
