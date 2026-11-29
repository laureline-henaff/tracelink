# tracelink

## Conventions de nommage des commits

Chaque titre de commit (et de pull request) suit ce format :

```
<Verbe> <ce que fait le changement> (#<numéro de PR>)
```

Exemple : `Ajoute un CLAUDE.md avec les conventions de nommage des commits (#4)`

### Règles

- **En français.**
- **Commence par un verbe au présent, à la 3e personne du singulier**, avec une majuscule : `Ajoute`, `Corrige`, `Renomme`, `Supprime`, `Met à jour`, `Regroupe`, `Rend`…
  On décrit ce que fait le commit (« Ajoute… »), pas ce qu'on a fait (« Ajouté… », « Ajout de… »).
- **Une seule phrase courte** (72 caractères maximum, numéro de PR compris), **sans point final**.
- **Pas de préfixe** de type `feat:`, `fix:`, `chore:` ni d'emoji.
- **Numéro de PR entre parenthèses à la fin** : `(#12)`.
  GitHub l'ajoute tout seul quand on fusionne avec **Squash and merge**, à partir du titre de la PR. Il ne faut donc pas l'écrire dans les commits de la branche, seulement donner à la PR un titre qui respecte ce format.
- **Corps facultatif** : après une ligne vide, expliquer *pourquoi* le changement est fait, si ce n'est pas évident.

### Pull requests

- Le titre de la PR suit le même format, sans le numéro : il devient le titre du commit final.
- Fusionner avec **Squash and merge**, pour obtenir un seul commit par PR, avec `(#N)` à la fin.

### Exemples (numéros de PR fictifs)

| ✅ À faire | ❌ À éviter |
|---|---|
| `Renomme le projet en tracelink et met à jour le README (#1)` | `Merge pull request #1` |
| `Corrige la Javadoc de Outils (#2)` | `fix: javadoc outils` |
| `Rend formaterNombre indépendant de la locale (#3)` | `Chnagement date pour test successif ==> division par zéro` |
| `Supprime jim des chemins et des noms de packages (#4)` | `Ajout readme.` |
