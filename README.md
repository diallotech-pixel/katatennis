# Revue de Code - TennisGame1

## Contexte

Ce document presente la revue de code de la classe `TennisGame1` du Kata Tennis.
L'objectif est d'identifier les mauvaises pratiques de conception (code smells) presentes dans ce code.

---

## Code smells identifies

### 1. Comparaison de chaines avec `==` au lieu de `.equals()`

**Localisation :** methode `wonPoint`

```java
if (playerName == "player1")
```

En Java, l'operateur `==` compare les references memoire et non le contenu des chaines.
Ce code peut fonctionner par chance grace au pool de String literals de la JVM, mais c'est
un bug potentiel si la chaine provient d'une source externe (saisie utilisateur, fichier, reseau).

**Correction attendue :**

```java
if ("player1".equals(playerName))
```

L'inversion (`"player1".equals(...)`) protege en plus contre un `NullPointerException`.

---

### 2. Nommage des variables non explicite

**Localisation :** attributs de la classe et variables locales

| Variable       | Probleme                                                              | Suggestion            |
|----------------|-----------------------------------------------------------------------|-----------------------|
| `m_score1`     | Prefixe `m_` issu de la notation hongroise, non conforme au camelCase Java | `player1Score`        |
| `m_score2`     | Idem                                                                  | `player2Score`        |
| `tempScore`    | Nom vague, ne revele pas l'intention                                  | `currentPlayerScore`  |
| `minusResult`  | Nom vague, ne decrit pas clairement la semantique                     | `scoreDifference`     |

La convention Java impose le camelCase pour les noms de variables d'instance.
Au-dela de la convention, le nom d'une variable doit reveler son intention dans le code.

---

### 3. Methode `getScore()` trop longue et responsabilite multiple

**Localisation :** methode `getScore`

Cette methode gere trois cas distincts dans un seul bloc monolithique :

- Le cas d'egalite (scores identiques)
- Le cas d'avantage ou de victoire (au moins un joueur a 4 points ou plus)
- Le cas general (scores differents, aucun joueur a 4 points)

Chaque cas devrait etre extrait dans une methode privee dediee pour respecter le
Single Responsibility Principle au niveau de la methode. Par exemple :

- `getScoreWhenEqual()`
- `getScoreWhenEndGame()`
- `getScoreForNormalPlay()`

---

### 4. Nombres magiques (Magic Numbers)

**Localisation :** methode `getScore`, conditions et switch

Les valeurs numeriques `0, 1, 2, 3, 4` apparaissent directement dans le code sans explication.

```java
if (m_score1 >= 4 || m_score2 >= 4)
```

Cette condition ne revele rien au lecteur sans connaissance prealable des regles du tennis.

**Correction attendue :** utiliser des constantes nommees.

```java
private static final int MINIMUM_POINTS_TO_WIN = 4;
private static final int ADVANTAGE_DIFFERENCE = 1;
private static final int WIN_DIFFERENCE = 2;
```

---

### 5. Chaines de caracteres en dur (Hardcoded Strings)

**Localisation :** ensemble de la classe

Les chaines `"player1"`, `"Love"`, `"Fifteen"`, `"Thirty"`, `"Forty"`, `"Deuce"`,
`"Advantage player1"`, `"Win for player1"`, etc. sont dispersees dans tout le code.

Cela pose deux problemes :

- **Risque d'erreur** : une faute de frappe dans une chaine ne sera pas detectee a la compilation.
- **Difficulte de maintenance** : pour modifier un libelle, il faut chercher dans tout le code.

**Correction attendue :** centraliser ces valeurs dans des constantes, un tableau ou une Map.

```java
private static final String[] SCORE_NAMES = {"Love", "Fifteen", "Thirty", "Forty"};
```

---

### 6. Complexite cyclomatique elevee

**Localisation :** methode `getScore`

La methode enchaine :

- Des blocs `if / else if / else` imbriques
- Deux instructions `switch`
- Une boucle `for`
- Des conditions composees (`m_score1 >= 4 || m_score2 >= 4`)

Cette complexite rend le code difficile a lire, a tester de maniere isolee et a faire evoluer.
C'est l'issue majeure que SonarLint signalerait en priorite.

---

### 7. Boucle `for` inutilement obscure

**Localisation :** troisieme bloc de `getScore`

```java
for (int i = 1; i < 3; i++) {
    if (i == 1) tempScore = m_score1;
    else { score += "-"; tempScore = m_score2; }
    switch(tempScore) { ... }
}
```

Ce code utilise une boucle pour traiter exactement deux valeurs, avec un `if` a l'interieur
pour distinguer les deux iterations. C'est du code trompeur : la structure suggere une iteration
generique alors qu'il s'agit d'un traitement sequentiel de deux scores.

**Correction attendue :** remplacer par deux appels explicites a une methode de conversion.

```java
private String convertScoreToTerm(int score) {
    switch (score) {
        case 0: return "Love";
        case 1: return "Fifteen";
        case 2: return "Thirty";
        case 3: return "Forty";
        default: return "";
    }
}
```

---

### 8. Concatenation de chaines avec `+=` dans une boucle

**Localisation :** troisieme bloc de `getScore`

```java
score += "Fifteen";
```

En Java, chaque concatenation avec `+=` cree un nouvel objet `String` intermediaire.
Dans ce cas precis, l'impact est negligeable vu la taille de la boucle, mais c'est une
mauvaise habitude a eviter. Un `StringBuilder` ou une approche sans concatenation
serait plus appropriee dans un contexte professionnel.

---

### 9. Noms des joueurs stockes mais jamais utilises correctement

**Localisation :** constructeur, `wonPoint` et `getScore`

Le constructeur accepte `player1Name` et `player2Name`, mais :

- `wonPoint` compare avec la chaine en dur `"player1"` au lieu d'utiliser `player1Name`.
- `getScore` retourne `"Advantage player1"` en dur au lieu d'utiliser le nom reel du joueur.

Le code est donc incoherent : il recoit des noms personnalises mais ne les exploite jamais.
Les attributs `player1Name` et `player2Name` sont inutiles en l'etat.

---

### 10. Absence de validation des entrees

**Localisation :** methode `wonPoint`

```java
public void wonPoint(String playerName) {
    if (playerName == "player1")
        m_score1 += 1;
    else
        m_score2 += 1;
}
```

Si `playerName` est `null` ou contient une valeur inattendue (par exemple `"player3"`),
le `else` s'execute silencieusement et incremente le score du joueur 2.
C'est un comportement par defaut dangereux qui masque les erreurs d'utilisation.

**Correction attendue :** ajouter une validation explicite.

```java
public void wonPoint(String playerName) {
    if (player1Name.equals(playerName)) {
        player1Score++;
    } else if (player2Name.equals(playerName)) {
        player2Score++;
    } else {
        throw new IllegalArgumentException("Joueur inconnu : " + playerName);
    }
}
```

---

## Synthese

| #  | Code Smell                                      | Severite |
|----|--------------------------------------------------|----------|
| 1  | Comparaison de chaines avec `==`                 | Majeure  |
| 2  | Nommage non explicite des variables              | Majeure  |
| 3  | Methode trop longue, responsabilite multiple     | Majeure  |
| 4  | Nombres magiques                                 | Majeure  |
| 5  | Chaines de caracteres en dur                     | Mineure  |
| 6  | Complexite cyclomatique elevee                   | Majeure  |
| 7  | Boucle for obscure et trompeuse                  | Majeure  |
| 8  | Concatenation de String avec += dans une boucle  | Mineure  |
| 9  | Attributs stockes mais jamais utilises           | Majeure  |
| 10 | Absence de validation des entrees                | Majeure  |
