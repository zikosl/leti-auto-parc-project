# Rapport LaTeX

Le document principal est `rapport.tex`. Depuis ce dossier, compilez-le deux fois
pour mettre à jour les références et le sommaire :

```sh
pdflatex rapport.tex
pdflatex rapport.tex
```

La structure contient les cinq sections du rapport. Les diagrammes Mermaid
modifiables se trouvent dans `diagrams/` ; leurs rendus PDF vectoriels sont
placés dans `images/` et intégrés aux sections 2 et 3. Après modification d'un
fichier `.mmd`, régénérez le PDF correspondant avec Mermaid CLI (`mmdc`). Les
captures d'écran sont aussi conservées dans `images/` et référencées dans
`sections/captures.tex`.

Les informations d'identification de la page de garde sont définies au début de
`rapport.tex`.
