![Windhauk](docs/branding/banner.png)

# Windhauk

Application Android native pour un seul utilisateur : un assistant personnel nommé **WIN**, un personnage de verre qui vit à l'écran.

Kotlin, Jetpack Compose, SDK Android 36.

## Direction artistique

- Noir pur `#000000`, blanc, et du bleu réservé aux seuls éléments fonctionnels.
- Verre à cœur sombre et arête lumineuse, jamais de dégradé.
- Une seule action pleine par écran ; le reste est tuile de verre ou texte.
- WIN est un personnage : tête écrasée, petit corps, ergots, anneau à la taille, socle. Huit expressions, physique au toucher, clignements, regard qui suit, double tap. Ce n'est pas une mascotte.

## Écrans

Accueil · Chat · Music Studio · Image Studio · Liste · Bibliothèque · Paramètres.

## Compilation

Chaque envoi sur `main` déclenche le workflow GitHub Actions, qui produit l'artefact `windhauk-debug` contenant l'APK de développement.

```bash
./gradlew :app:assembleDebug
```

## État

Squelette installable et direction artistique posée : personnage en couches, système de composants, accueil, bibliothèque, icône adaptative et marque. L'application n'a pas encore été éprouvée sur un téléphone physique.
