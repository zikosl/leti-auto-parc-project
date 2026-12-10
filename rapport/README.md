# Rapport LaTeX

Le document principal est `rapport.tex`. Depuis ce dossier, compilez-le deux fois
pour mettre à jour les références et le sommaire :

```sh
pdflatex rapport.tex
pdflatex rapport.tex
```

La structure contient les cinq sections du rapport. L'introduction est rédigée ;
les autres sections fournissent une base de travail, avec les diagrammes de cas
d'utilisation et de classes déjà intégrés. Placez les captures d'écran dans
`images/` en utilisant les noms référencés dans `sections/captures.tex`.

Les informations d'identification de la page de garde sont définies au début de
`rapport.tex`.
