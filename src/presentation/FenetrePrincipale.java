package presentation;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import metier.Camion;
import metier.VehiculeService;
import metier.Vehicule;
import metier.Voiture;

public class FenetrePrincipale extends JFrame {

    private static final String ROLE = "Gestionnaire";

    // Couleurs fixes (identiques en mode clair et sombre)
    private static final Color ROSE = new Color(212, 83, 126);
    private static final Color MENTHE = new Color(29, 158, 117);
    private static final Color DORE = new Color(224, 166, 58);

    // Format des dates saisies et affichées (strict : refuse le 31/02/2026)
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    // L'alerte de démarrage ne s'affiche qu'une fois par lancement du programme
    private static boolean alerteAffichee = false;

    // Couleurs qui changent selon le mode clair / sombre (voir Theme.java)
    private final Color PRUNE = Theme.PRUNE;
    private final Color PRUNE_FONCE = Theme.PRUNE_FONCE;
    private final Color CREME = Theme.CREME;
    private final Color CARTE = Theme.CARTE;
    private final Color BORDURE = Theme.BORDURE;
    private final Color TEXTE = Theme.TEXTE;
    private final Color LIGNE_ALT = Theme.LIGNE_ALT;
    private final Color GRIS = Theme.GRIS;

    private final VehiculeService service = new VehiculeService();

    private final JTextField txtImmat = new JTextField();
    private final JComboBox<String> cmbMarque = new CustomSelect<>();
    private final JComboBox<String> cmbModele = new CustomSelect<>();
    private final JComboBox<String> cmbType = new CustomSelect<>(new String[]{"Voiture", "Camion"});
    private final JLabel lblSpecifique = new JLabel("Nombre de places");
    private JLabel labelChampSpecifique;
    private final JTextField txtSpecifique = new JTextField();
    private final JCheckBox chkDispo = new JCheckBox("Véhicule disponible", true);
    private final JTextField txtAssurance = new JTextField();
    private final JTextField txtControle = new JTextField();

    private final JTextField txtRecherche = new JTextField(14);
    private final JComboBox<String> cmbTypeRecherche = new CustomSelect<>(new String[]{"Tous les types", "Voitures", "Camions"});
    private final JComboBox<String> cmbDisponibilite = new CustomSelect<>(new String[]{"Tous les statuts", "Disponibles", "Indisponibles"});
    private final JComboBox<String> cmbMarqueRecherche = new CustomSelect<>();
    private final JComboBox<String> cmbModeleRecherche = new CustomSelect<>();
    private boolean miseAJourFiltresCatalogue;
    private final JButton btnSupprimerSelection = bouton("Supprimer la sélection", new Color(160, 65, 75));
    private final JComboBox<String> cmbFiltre = new JComboBox<>(new String[]{
        "Tous", "Voitures", "Camions", "Disponibles", "Non disponibles"});

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Immatriculation", "Marque", "Modèle", "Type", "Places / capacité", "Disponible", "Assurance", "Contrôle tech."}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return c == 5; }
        @Override
        public Class<?> getColumnClass(int c) { return c == 5 ? Boolean.class : Object.class; }
    };
    private final JTable table = new JTable(modele);

    private final JLabel lblVoitures = new JLabel();
    private final JLabel lblCamions = new JLabel();
    private final JLabel lblDispos = new JLabel();
    private final JLabel lblAlertes = new JLabel();

    private final List<JButton> boutonsMenu = new ArrayList<>();
    private final JLabel lblTotal = new JLabel();
    private final JPanel graphiquesDashboard = new JPanel(new GridLayout(1, 2, 12, 0));
    private final CardLayout pagesLayout = new CardLayout();
    private final JPanel pages = new JPanel(pagesLayout);
    private final CatalogueList listeMarques = new CatalogueList("Aucune marque enregistrée");
    private final CatalogueList listeModeles = new CatalogueList("Aucun modèle pour cette marque");
    private JLabel lblTitreModeles;
    private final JLabel lblNomUtilisateur = new JLabel();
    private JLabel lblAvatar;
    private final JTextField txtNomUtilisateur = new JTextField();
    private final JPasswordField txtMotDePasseActuel = new JPasswordField();
    private final JPasswordField txtNouveauMotDePasse = new JPasswordField();
    private final JPasswordField txtConfirmerMotDePasse = new JPasswordField();
    private final JLabel lblMessageNom = new JLabel(" ");
    private final JLabel lblMessageMotDePasse = new JLabel(" ");
    private final JLabel lblPageTitre = new JLabel();
    private final JLabel lblPageSousTitre = new JLabel();
    private List<Vehicule> vehiculesCourants = new ArrayList<>();
    private String vueCourante = "all";
    private Source sourceCourante = service::lister;

    public FenetrePrincipale() {
        super("Gestion d'un parc automobile");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(CREME);
        setLayout(new BorderLayout());

        add(creerMenu(), BorderLayout.WEST);
        add(creerContenu(), BorderLayout.CENTER);
        ouvrirPage("dashboard", "Tableau de bord", "Vue rapide de votre parc automobile");

        configurerTable();
        cmbType.addActionListener(e -> majLibelle());
        cmbMarque.addActionListener(e -> actualiserModelesFormulaire(null));
        appliquerStyleChamp(txtImmat);
        appliquerStyleChamp(txtSpecifique);
        appliquerStyleChamp(txtAssurance);
        appliquerStyleChamp(txtControle);
        // The search field is borderless inside its single rounded search container.
        appliquerStyleChamp(cmbMarque);
        appliquerStyleChamp(cmbModele);
        appliquerStyleChamp(cmbType);
        appliquerStyleChamp(cmbTypeRecherche);
        appliquerStyleChamp(cmbDisponibilite);
        appliquerStyleChamp(cmbMarqueRecherche);
        appliquerStyleChamp(cmbModeleRecherche);
        appliquerStyleChamp(txtNomUtilisateur);
        appliquerStyleChamp(txtMotDePasseActuel);
        appliquerStyleChamp(txtNouveauMotDePasse);
        appliquerStyleChamp(txtConfirmerMotDePasse);
        cmbDisponibilite.addActionListener(e -> { if ("availability".equals(vueCourante)) refreshVue(); });
        ((AbstractDocument) txtAssurance.getDocument()).setDocumentFilter(new FiltreDateSlash(txtAssurance));
        ((AbstractDocument) txtControle.getDocument()).setDocumentFilter(new FiltreDateSlash(txtControle));

        setSize(1200, 760);
        setMinimumSize(new Dimension(1100, 740));
        setLocationRelativeTo(null);
        charger(null);
        SwingUtilities.invokeLater(this::alerteDemarrage);
    }

    // =====================================================
    //                 CONSTRUCTION DE L'INTERFACE
    // =====================================================
    private JPanel creerMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(PRUNE_FONCE);
        menu.setBorder(new EmptyBorder(16, 12, 16, 12));
        menu.setPreferredSize(new Dimension(210, 0));

        JPanel profil = new JPanel(new BorderLayout(10, 0));
        profil.setOpaque(false);
        profil.setAlignmentX(Component.LEFT_ALIGNMENT);
        profil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        lblAvatar = new JLabel(initiales(ConfigurationUtilisateur.getNom()), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ROSE);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblAvatar.setForeground(Color.WHITE);
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAvatar.setPreferredSize(new Dimension(42, 42));
        JPanel infos = new JPanel(new GridLayout(2, 1));
        infos.setOpaque(false);
        lblNomUtilisateur.setText(ConfigurationUtilisateur.getNom());
        lblNomUtilisateur.setForeground(Color.WHITE);
        lblNomUtilisateur.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel role = new JLabel(ROLE);
        role.setForeground(new Color(244, 192, 209));
        role.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infos.add(lblNomUtilisateur);
        infos.add(role);
        profil.add(lblAvatar, BorderLayout.WEST);
        profil.add(infos, BorderLayout.CENTER);
        menu.add(profil);
        menu.add(Box.createVerticalStrut(22));

        menu.add(entreeMenu("Tableau de bord", true, e -> ouvrirPage("dashboard", "Tableau de bord", "Vue rapide de votre parc automobile")));
        menu.add(Box.createVerticalStrut(5));
        menu.add(entreeMenu("Voitures", true, e -> ouvrirListe("cars", "Voitures", service::listerVoitures)));
        menu.add(Box.createVerticalStrut(5));
        menu.add(entreeMenu("Camions", true, e -> ouvrirListe("trucks", "Camions", service::listerCamions)));
        menu.add(Box.createVerticalStrut(5));
        menu.add(entreeMenu("Disponibilité", true, e -> ouvrirListe("availability", "Disponibilité", "Gérez les véhicules disponibles et indisponibles", service::lister)));
        menu.add(Box.createVerticalStrut(5));
        menu.add(entreeMenu("Marques et modèles", true, e -> ouvrirCatalogue()));
        menu.add(Box.createVerticalGlue());
        menu.add(entreeMenu("Paramètres", true, e -> ouvrirParametres()));
        menu.add(Box.createVerticalStrut(5));
        menu.add(entreeMenu(Theme.estSombre() ? "Mode clair" : "Mode sombre", false, e -> basculerTheme()));
        menu.add(Box.createVerticalStrut(5));
        menu.add(entreeMenu("Quitter", false, e -> quitter()));

        activerMenu(boutonsMenu.get(0));
        return menu;
    }

    // suivi == true : l'entrée devient "active" (rose) quand on clique dessus
    private JButton entreeMenu(String texte, boolean suivi, java.awt.event.ActionListener action) {
        JButton b = new JButton(texte);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setForeground(new Color(232, 211, 236));
        b.setBackground(PRUNE_FONCE);
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            if (suivi) activerMenu(b);
            action.actionPerformed(e);
        });
        if (suivi) boutonsMenu.add(b);
        return b;
    }

    private void activerMenu(JButton actif) {
        for (JButton b : boutonsMenu) {
            boolean on = (b == actif);
            b.setBackground(on ? ROSE : PRUNE_FONCE);
            b.setForeground(on ? Color.WHITE : new Color(232, 211, 236));
        }
    }

    private JPanel creerContenu() {
        pages.setBackground(CREME);
        pages.add(creerDashboardPage(), "dashboard");
        pages.add(creerListePage(), "list");
        pages.add(creerCataloguePage(), "catalogue");
        pages.add(creerParametresPage(), "settings");
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CREME);
        root.add(creerPageHeader(), BorderLayout.NORTH);
        root.add(pages, BorderLayout.CENTER);
        return root;
    }

    private JPanel creerPageHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(CREME);
        header.setBorder(new EmptyBorder(22, 24, 14, 24));
        lblPageTitre.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblPageTitre.setForeground(Theme.TITRE);
        lblPageSousTitre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPageSousTitre.setForeground(GRIS);
        header.add(lblPageTitre);
        header.add(lblPageSousTitre);
        return header;
    }

    private JPanel creerDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(CREME);
        page.setBorder(new EmptyBorder(4, 24, 24, 24));

        JPanel contenu = new JPanel(new BorderLayout(0, 18));
        contenu.setOpaque(false);
        contenu.add(creerBanniere(), BorderLayout.NORTH);

        JPanel resume = new JPanel(new BorderLayout(0, 10));
        resume.setOpaque(false);
        JLabel titreResume = new JLabel("Votre flotte en un coup d'œil");
        titreResume.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titreResume.setForeground(Theme.TITRE);
        resume.add(titreResume, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(creerCarteDashboard(lblTotal, "Véhicules au total", PRUNE,
                () -> ouvrirListe("all", "Tous les véhicules", service::lister)));
        cards.add(creerCarteDashboard(lblVoitures, "Voitures", ROSE,
                () -> ouvrirListe("cars", "Voitures", service::listerVoitures)));
        cards.add(creerCarteDashboard(lblCamions, "Camions", PRUNE,
                () -> ouvrirListe("trucks", "Camions", service::listerCamions)));
        cards.add(creerCarteDashboard(lblDispos, "Disponibles", MENTHE,
                () -> ouvrirListe("availability", "Disponibilité", "Gérez les véhicules disponibles et indisponibles", service::lister)));
        resume.add(cards, BorderLayout.CENTER);
        contenu.add(resume, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout(0, 12));
        bas.setOpaque(false);
        JLabel titreActivite = new JLabel("Répartition et disponibilité");
        titreActivite.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titreActivite.setForeground(Theme.TITRE);
        bas.add(titreActivite, BorderLayout.NORTH);
        graphiquesDashboard.setOpaque(false);
        graphiquesDashboard.setPreferredSize(new Dimension(0, 205));
        bas.add(graphiquesDashboard, BorderLayout.CENTER);
        JPanel alerte = creerStatIndicateur(lblAlertes, "Échéances à surveiller", DORE);
        alerte.setPreferredSize(new Dimension(0, 72));
        bas.add(alerte, BorderLayout.SOUTH);

        page.add(contenu, BorderLayout.NORTH);
        page.add(bas, BorderLayout.CENTER);
        return page;
    }

    private JPanel creerCarteDashboard(JLabel valeur, String titre, Color couleur, Runnable action) {
        JPanel carte = creerIndicateur(valeur, titre, couleur);
        carte.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        carte.setToolTipText("Afficher " + titre.toLowerCase());
        MouseAdapter ouvrir = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
            @Override public void mouseEntered(MouseEvent e) { carte.setBackground(Theme.estSombre() ? new Color(62, 52, 69) : new Color(255, 250, 253)); }
            @Override public void mouseExited(MouseEvent e) { carte.setBackground(CARTE); }
        };
        carte.addMouseListener(ouvrir);
        for (Component component : carte.getComponents()) component.addMouseListener(ouvrir);
        return carte;
    }

    private JPanel creerCataloguePage() {
        JPanel page = new JPanel(new GridLayout(1, 2, 16, 0));
        page.setBackground(CREME);
        page.setBorder(new EmptyBorder(4, 24, 24, 24));
        page.add(creerCatalogueColonne("Marques", listeMarques, this::ajouterMarqueCatalogue, this::renommerMarqueCatalogue, this::supprimerMarqueCatalogue));
        page.add(creerCatalogueColonne("Choisissez une marque pour voir ses modèles", listeModeles, this::ajouterModeleCatalogue, this::renommerModeleCatalogue, this::supprimerModeleCatalogue));
        listeMarques.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualiserListeModeles();
        });
        return page;
    }

    private JPanel creerCatalogueColonne(String titre, JList<String> liste, Runnable ajouter, Runnable renommer, Runnable supprimer) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARTE);
        panel.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(BORDURE, 14), new EmptyBorder(14, 14, 14, 14)));
        JLabel label = new JLabel(titre);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(Theme.TITRE);
        if (liste == listeModeles) lblTitreModeles = label;
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        liste.setBackground(CARTE);
        liste.setFixedCellHeight(42);
        liste.setSelectionBackground(new Color(250, 228, 238));
        liste.setSelectionForeground(PRUNE_FONCE);
        liste.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> source, Object value, int index,
                    boolean selected, boolean focus) {
                JLabel cell = (JLabel) super.getListCellRendererComponent(source, value, index, selected, focus);
                cell.setBorder(new EmptyBorder(0, 14, 0, 10));
                cell.setOpaque(true);
                cell.setBackground(selected ? new Color(250, 228, 238) : CARTE);
                cell.setForeground(selected ? PRUNE_FONCE : TEXTE);
                cell.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 14));
                return cell;
            }
        });
        JScrollPane scroll = new JScrollPane(liste);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CARTE);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton add = bouton("+ Ajouter", MENTHE);
        JButton rename = bouton("Renommer", PRUNE);
        JButton del = bouton("Supprimer", new Color(160, 65, 75));
        add.addActionListener(e -> ajouter.run());
        rename.addActionListener(e -> renommer.run());
        del.addActionListener(e -> supprimer.run());
        actions.add(add);
        actions.add(rename);
        actions.add(del);
        panel.add(label, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void ouvrirCatalogue() {
        lblPageTitre.setText("Marques et modèles");
        lblPageSousTitre.setText("Gérez les marques et les modèles disponibles pour les véhicules");
        pagesLayout.show(pages, "catalogue");
        chargerCatalogues();
    }

    private void chargerCatalogues() {
        try {
            String selected = listeMarques.getSelectedValue();
            Object selectedCombo = cmbMarque.getSelectedItem();
            DefaultListModel<String> marques = (DefaultListModel<String>) listeMarques.getModel();
            marques.clear();
            for (String marque : service.listerMarques()) marques.addElement(marque);
            if (selected != null && marques.contains(selected)) listeMarques.setSelectedValue(selected, true);
            if (listeMarques.getSelectedIndex() < 0 && !marques.isEmpty()) listeMarques.setSelectedIndex(0);
            chargerMarquesCombo(selectedCombo == null ? null : selectedCombo.toString());
            actualiserModelesFormulaire(null);
            actualiserListeModeles();
        } catch (SQLException ex) { erreur(ex); }
    }

    private void actualiserListeModeles() {
        DefaultListModel<String> modeles = (DefaultListModel<String>) listeModeles.getModel();
        modeles.clear();
        String marque = listeMarques.getSelectedValue();
        if (lblTitreModeles != null) lblTitreModeles.setText(marque == null
                ? "Choisissez une marque pour voir ses modèles" : "Modèles · " + marque);
        if (marque == null) return;
        try { for (String modele : service.listerModeles(marque)) modeles.addElement(modele); }
        catch (SQLException ex) { erreur(ex); }
    }

    private void actualiserModelesFormulaire(String selection) {
        if (cmbModele == null || cmbMarque == null) return;
        cmbModele.removeAllItems();
        Object chosen = cmbMarque.getSelectedItem();
        if (!(chosen instanceof String) || ((String) chosen).trim().isEmpty()) return;
        try {
            for (String modele : service.listerModeles((String) chosen)) cmbModele.addItem(modele);
            if (selection != null) cmbModele.setSelectedItem(selection);
        } catch (SQLException ex) { erreur(ex); }
    }

    private void ajouterMarqueCatalogue() {
        String nom = demanderTexte(this, "Nouvelle marque", "Nom de la marque", "");
        if (nom == null) return;
        try { service.ajouterMarque(nom); chargerCatalogues(); listeMarques.setSelectedValue(nom.trim(), true); }
        catch (Exception ex) { erreur(ex); }
    }

    private void ajouterModeleCatalogue() {
        String marque = listeMarques.getSelectedValue();
        if (marque == null) { JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une marque."); return; }
        String nom = demanderTexte(this, "Nouveau modèle", "Nom du modèle pour " + marque, "");
        if (nom == null) return;
        try { service.ajouterModele(marque, nom); chargerCatalogues(); listeModeles.setSelectedValue(nom.trim(), true); }
        catch (Exception ex) { erreur(ex); }
    }

    private void renommerMarqueCatalogue() {
        String ancien = listeMarques.getSelectedValue();
        if (ancien == null) return;
        String nouveau = demanderTexte(this, "Renommer la marque", "Nouveau nom", ancien);
        if (nouveau == null || nouveau.trim().isEmpty()) return;
        try { service.renommerMarque(ancien, nouveau); chargerCatalogues(); listeMarques.setSelectedValue(nouveau.trim(), true); }
        catch (Exception ex) { erreur(ex); }
    }

    private void renommerModeleCatalogue() {
        String marque = listeMarques.getSelectedValue(), ancien = listeModeles.getSelectedValue();
        if (marque == null || ancien == null) return;
        String nouveau = demanderTexte(this, "Renommer le modèle", "Nouveau nom", ancien);
        if (nouveau == null || nouveau.trim().isEmpty()) return;
        try { service.renommerModele(marque, ancien, nouveau); chargerCatalogues(); listeModeles.setSelectedValue(nouveau.trim(), true); }
        catch (Exception ex) { erreur(ex); }
    }

    private void supprimerMarqueCatalogue() {
        String nom = listeMarques.getSelectedValue();
        if (nom == null) return;
        if (JOptionPane.showConfirmDialog(this, "Supprimer la marque « " + nom + " » et ses modèles ?", "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.supprimerMarque(nom); chargerCatalogues(); }
        catch (Exception ex) { erreur(new IllegalArgumentException("Impossible de supprimer cette marque : elle peut être utilisée par un véhicule ou un modèle.")); }
    }

    private void supprimerModeleCatalogue() {
        String marque = listeMarques.getSelectedValue(), modele = listeModeles.getSelectedValue();
        if (marque == null || modele == null) return;
        if (JOptionPane.showConfirmDialog(this, "Supprimer le modèle « " + modele + " » ?", "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.supprimerModele(marque, modele); chargerCatalogues(); }
        catch (Exception ex) { erreur(new IllegalArgumentException("Impossible de supprimer ce modèle : il est utilisé par un véhicule.")); }
    }

    private JPanel creerParametresPage() {
        JPanel page = new JPanel(new GridLayout(1, 2, 16, 0));
        page.setBackground(CREME);
        page.setBorder(new EmptyBorder(4, 24, 24, 24));

        JPanel nomCard = carteParametres("Nom du profil", "Ce nom s'affiche dans la barre latérale.");
        JPanel nameBody = colonneParametres();
        nameBody.add(groupeParametres("Nom affiché", txtNomUtilisateur));
        nameBody.add(Box.createVerticalGlue());
        nomCard.add(nameBody, BorderLayout.CENTER);
        JPanel nomActions = new JPanel(new BorderLayout());
        nomActions.setOpaque(false);
        styliserMessage(lblMessageNom);
        JButton enregistrerNom = bouton("Enregistrer le nom", MENTHE);
        enregistrerNom.addActionListener(e -> enregistrerNomUtilisateur());
        nomActions.add(lblMessageNom, BorderLayout.CENTER);
        nomActions.add(enregistrerNom, BorderLayout.SOUTH);
        nomCard.add(nomActions, BorderLayout.SOUTH);

        JPanel motDePasseCard = carteParametres("Mot de passe", "Utilisez au moins 8 caractères pour le nouveau mot de passe.");
        JPanel passwordFields = colonneParametres();
        passwordFields.add(groupeParametres("Mot de passe actuel", txtMotDePasseActuel));
        passwordFields.add(Box.createVerticalStrut(10));
        passwordFields.add(groupeParametres("Nouveau mot de passe", txtNouveauMotDePasse));
        passwordFields.add(Box.createVerticalStrut(10));
        passwordFields.add(groupeParametres("Confirmer le nouveau mot de passe", txtConfirmerMotDePasse));
        passwordFields.add(Box.createVerticalGlue());
        motDePasseCard.add(passwordFields, BorderLayout.CENTER);
        JPanel passwordActions = new JPanel(new BorderLayout());
        passwordActions.setOpaque(false);
        styliserMessage(lblMessageMotDePasse);
        JButton enregistrerMotDePasse = bouton("Changer le mot de passe", PRUNE);
        enregistrerMotDePasse.addActionListener(e -> enregistrerMotDePasse());
        passwordActions.add(lblMessageMotDePasse, BorderLayout.CENTER);
        passwordActions.add(enregistrerMotDePasse, BorderLayout.SOUTH);
        motDePasseCard.add(passwordActions, BorderLayout.SOUTH);

        page.add(nomCard);
        page.add(motDePasseCard);
        return page;
    }

    private JPanel carteParametres(String titre, String description) {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(CARTE);
        card.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(BORDURE, 14), new EmptyBorder(20, 20, 20, 20)));
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 6));
        heading.setOpaque(false);
        JLabel title = new JLabel(titre);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Theme.TITRE);
        JLabel subtitle = new JLabel(description);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(GRIS);
        heading.add(title);
        heading.add(subtitle);
        card.add(heading, BorderLayout.NORTH);
        return card;
    }

    private JPanel groupeParametres(String label, JComponent field) {
        field.setPreferredSize(new Dimension(260, 38));
        field.setMinimumSize(new Dimension(100, 38));
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);
        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TEXTE);
        group.add(title, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        group.setPreferredSize(new Dimension(300, 66));
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        return group;
    }

    private JPanel colonneParametres() {
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setOpaque(false);
        return column;
    }

    private void styliserMessage(JLabel message) {
        message.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        message.setForeground(GRIS);
        message.setBorder(new EmptyBorder(8, 0, 8, 0));
    }

    private String demanderTexte(Component parent, String titre, String libelle, String valeurInitiale) {
        JTextField field = new JTextField(valeurInitiale == null ? "" : valeurInitiale, 24);
        appliquerStyleChamp(field);
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(CARTE);
        content.setBorder(new EmptyBorder(8, 4, 4, 4));
        JLabel label = new JLabel(libelle);
        label.setForeground(TEXTE);
        content.add(label, BorderLayout.NORTH);
        content.add(field, BorderLayout.CENTER);
        int result = JOptionPane.showConfirmDialog(parent, content, titre,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return result == JOptionPane.OK_OPTION ? field.getText().trim() : null;
    }

    private void ouvrirParametres() {
        lblPageTitre.setText("Paramètres");
        lblPageSousTitre.setText("Gérez votre nom de profil et votre mot de passe");
        txtNomUtilisateur.setText(ConfigurationUtilisateur.getNom());
        lblMessageNom.setText(" ");
        lblMessageMotDePasse.setText(" ");
        pagesLayout.show(pages, "settings");
    }

    private void enregistrerNomUtilisateur() {
        try {
            ConfigurationUtilisateur.setNom(txtNomUtilisateur.getText());
            String nom = ConfigurationUtilisateur.getNom();
            lblNomUtilisateur.setText(nom);
            lblAvatar.setText(initiales(nom));
            lblMessageNom.setForeground(MENTHE);
            lblMessageNom.setText("Nom mis à jour.");
        } catch (IllegalArgumentException ex) {
            lblMessageNom.setForeground(new Color(190, 55, 65));
            lblMessageNom.setText(ex.getMessage());
        }
    }

    private void enregistrerMotDePasse() {
        char[] actuel = txtMotDePasseActuel.getPassword();
        char[] nouveau = txtNouveauMotDePasse.getPassword();
        char[] confirmation = txtConfirmerMotDePasse.getPassword();
        try {
            if (!java.util.Arrays.equals(nouveau, confirmation)) {
                throw new IllegalArgumentException("La confirmation ne correspond pas au nouveau mot de passe.");
            }
            ConfigurationUtilisateur.changerMotDePasse(actuel, nouveau);
            txtMotDePasseActuel.setText("");
            txtNouveauMotDePasse.setText("");
            txtConfirmerMotDePasse.setText("");
            lblMessageMotDePasse.setForeground(MENTHE);
            lblMessageMotDePasse.setText("Mot de passe modifié.");
        } catch (IllegalArgumentException ex) {
            lblMessageMotDePasse.setForeground(new Color(190, 55, 65));
            lblMessageMotDePasse.setText(ex.getMessage());
        } finally {
            java.util.Arrays.fill(actuel, '\0');
            java.util.Arrays.fill(nouveau, '\0');
            java.util.Arrays.fill(confirmation, '\0');
        }
    }

    private JPanel creerStatIndicateur(JLabel valeur, String titre, Color couleur) {
        JPanel card = creerIndicateur(valeur, titre, couleur);
        card.setPreferredSize(new Dimension(0, 76));
        return card;
    }

    private JPanel creerListePage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(CREME);
        page.setBorder(new EmptyBorder(0, 16, 18, 16));
        page.add(creerCentre(), BorderLayout.CENTER);
        return page;
    }

    private void ouvrirPage(String page, String titre, String sousTitre) {
        lblPageTitre.setText(titre);
        lblPageSousTitre.setText(sousTitre);
        pagesLayout.show(pages, page);
        if ("dashboard".equals(page)) majResume();
    }

    private void ouvrirListe(String cle, String titre, Source source) {
        ouvrirListe(cle, titre, "Recherchez, modifiez et gérez les véhicules de cette vue", source);
    }

    private void ouvrirListe(String cle, String titre, String sousTitre, Source source) {
        vueCourante = cle;
        sourceCourante = source;
        lblPageTitre.setText(titre);
        lblPageSousTitre.setText(sousTitre);
        pagesLayout.show(pages, "list");
        txtRecherche.setText("");
        cmbTypeRecherche.setSelectedIndex(0);
        chargerFiltresCatalogue();
        boolean filterTypeVisible = !"cars".equals(cle) && !"trucks".equals(cle);
        cmbTypeRecherche.setVisible(filterTypeVisible);
        cmbDisponibilite.setVisible("availability".equals(cle));
        cmbDisponibilite.setSelectedIndex(0);
        if (cmbTypeRecherche.getParent() != null) {
            cmbTypeRecherche.getParent().revalidate();
            cmbTypeRecherche.getParent().repaint();
        }
        try { charger(scoperListe(source.obtenir())); } catch (Exception ex) { erreur(ex); }
    }

    private JPanel creerIndicateur(JLabel valeur, String titre, Color couleur) {
        JPanel carte = new JPanel(new GridLayout(2, 1, 0, 4));
        carte.setBackground(CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(BORDURE, 14), new EmptyBorder(10, 14, 10, 14)));
        valeur.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valeur.setForeground(couleur);
        JLabel label = new JLabel(titre);
        label.setForeground(TEXTE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        carte.add(valeur);
        carte.add(label);
        carte.setPreferredSize(new Dimension(180, 64));
        return carte;
    }

    private JPanel creerBanniere() {
        Banniere b = new Banniere();
        b.setLayout(new BorderLayout());
        b.setPreferredSize(new Dimension(0, 110));
        JPanel texte = new JPanel(new GridLayout(2, 1));
        texte.setOpaque(false);
        texte.setBorder(new EmptyBorder(26, 28, 0, 0));
        JLabel t1 = new JLabel("Bienvenue " + ConfigurationUtilisateur.getNom());
        t1.setForeground(Color.WHITE);
        t1.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel t2 = new JLabel("Gérez votre parc automobile en un coup d'oeil");
        t2.setForeground(new Color(244, 192, 209));
        t2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        texte.add(t1);
        texte.add(t2);
        b.add(texte, BorderLayout.WEST);
        return b;
    }

    private JPanel creerStats() {
        JPanel p = new JPanel(new GridLayout(1, 4, 10, 0));
        p.setBackground(CREME);
        p.setBorder(new EmptyBorder(0, 12, 0, 12));
        p.add(carteStat(lblVoitures, ROSE));
        p.add(carteStat(lblCamions, PRUNE));
        p.add(carteStat(lblDispos, MENTHE));
        p.add(carteStat(lblAlertes, DORE));
        return p;
    }

    private JPanel carteStat(JLabel label, Color couleur) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(CARTE);
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE), new EmptyBorder(10, 16, 10, 16)));
        label.setForeground(couleur);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        c.add(label, BorderLayout.CENTER);
        return c;
    }

    private JPanel creerFormulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(CARTE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                new EmptyBorder(14, 14, 14, 14)));
        p.setPreferredSize(new Dimension(260, 0));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JLabel titre = new JLabel("Informations du véhicule");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titre.setForeground(Theme.TITRE);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 8, 0);
        p.add(titre, g);

        int y = 1;
        y = ajouterChamp(p, g, y, new JLabel("Immatriculation"), txtImmat);
        y = ajouterChamp(p, g, y, new JLabel("Marque"), cmbMarque);
        y = ajouterChamp(p, g, y, new JLabel("Modèle"), cmbModele);
        y = ajouterChamp(p, g, y, new JLabel("Type de véhicule"), cmbType);
        y = ajouterChamp(p, g, y, lblSpecifique, txtSpecifique);

        // Dates d'échéance (facultatives), côte à côte
        JPanel dates = new JPanel(new GridLayout(2, 2, 8, 2));
        dates.setBackground(CARTE);
        JLabel lblAssur = new JLabel("Assurance");
        JLabel lblCtrl = new JLabel("Contrôle tech.");
        for (JLabel l : new JLabel[]{lblAssur, lblCtrl}) {
            l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            l.setForeground(TEXTE);
        }
        txtAssurance.setToolTipText("Format : jj/mm/aaaa (facultatif)");
        txtControle.setToolTipText("Format : jj/mm/aaaa (facultatif)");
        txtAssurance.setPreferredSize(new Dimension(100, 28));
        txtControle.setPreferredSize(new Dimension(100, 28));
        dates.add(lblAssur);
        dates.add(lblCtrl);
        dates.add(txtAssurance);
        dates.add(txtControle);
        g.gridy = y++;
        g.insets = new Insets(8, 0, 2, 0);
        p.add(dates, g);

        chkDispo.setBackground(CARTE);
        chkDispo.setForeground(TEXTE);
        g.gridy = y++;
        g.insets = new Insets(6, 0, 0, 0);
        p.add(chkDispo, g);

        JPanel boutons = new JPanel(new GridLayout(3, 2, 8, 8));
        boutons.setBackground(CARTE);
        JButton btnAjouter = bouton("Ajouter", MENTHE);
        JButton btnModifier = bouton("Modifier", ROSE);
        JButton btnSupprimer = bouton("Supprimer", PRUNE);
        JButton btnVider = bouton("Vider", GRIS);
        JButton btnDispo = bouton("Dispo oui/non", DORE);
        JButton btnQuitter = bouton("Quitter", new Color(120, 110, 125));
        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnVider.addActionListener(e -> vider());
        btnDispo.addActionListener(e -> changerDisponibilite());
        btnQuitter.addActionListener(e -> quitter());
        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);
        boutons.add(btnVider);
        boutons.add(btnDispo);
        boutons.add(btnQuitter);

        g.gridy = y++;
        g.insets = new Insets(14, 0, 0, 0);
        p.add(boutons, g);

        g.gridy = y;
        g.weighty = 1;
        g.fill = GridBagConstraints.VERTICAL;
        p.add(Box.createVerticalGlue(), g);
        return p;
    }

    private int ajouterChamp(JPanel p, GridBagConstraints g, int y, JLabel label, JComponent champ) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(TEXTE);
        champ.setPreferredSize(new Dimension(200, 28));
        g.gridy = y++;
        g.insets = new Insets(6, 0, 1, 0);
        p.add(label, g);
        g.gridy = y++;
        g.insets = new Insets(0, 0, 2, 0);
        p.add(champ, g);
        return y;
    }

    private JPanel creerCentre() {
        JPanel centre = new JPanel(new BorderLayout(0, 8));
        centre.setBackground(CREME);

        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        barre.setBackground(CARTE);
        barre.setBorder(BorderFactory.createLineBorder(BORDURE));

        JButton btnAjouter = bouton("+ Ajouter un véhicule", MENTHE);
        JButton btnChercher = bouton("Rechercher", ROSE);
        JButton btnEditer = bouton("Modifier", PRUNE);
        JButton btnTout = bouton("Actualiser", GRIS);
        btnAjouter.addActionListener(e -> ouvrirFormulaire(null));
        btnEditer.addActionListener(e -> {
            Vehicule selected = vehiculeSelectionne();
            if (selected != null) ouvrirFormulaire(selected);
        });
        btnSupprimerSelection.addActionListener(e -> supprimerSelection());
        btnChercher.addActionListener(e -> rechercher());
        btnTout.addActionListener(e -> afficherTout());
        txtRecherche.addActionListener(e -> rechercher());

        barre.add(btnAjouter);
        JLabel searchIcon = new JLabel("⌕");
        searchIcon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 22));
        searchIcon.setForeground(GRIS);
        txtRecherche.setToolTipText("Rechercher par immatriculation, marque ou modèle");
        JPanel champRecherche = new JPanel(new BorderLayout(6, 0));
        champRecherche.setBackground(CARTE);
        champRecherche.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(BORDURE, 12), new EmptyBorder(2, 10, 2, 10)));
        txtRecherche.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));
        txtRecherche.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                champRecherche.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(ROSE, 12), new EmptyBorder(2, 10, 2, 10)));
            }
            @Override public void focusLost(FocusEvent e) {
                champRecherche.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(BORDURE, 12), new EmptyBorder(2, 10, 2, 10)));
            }
        });
        champRecherche.add(searchIcon, BorderLayout.WEST);
        champRecherche.add(txtRecherche, BorderLayout.CENTER);
        champRecherche.setPreferredSize(new Dimension(210, 34));
        barre.add(champRecherche);
        barre.add(cmbTypeRecherche);
        cmbMarqueRecherche.setToolTipText("Filtrer par marque");
        cmbModeleRecherche.setToolTipText("Filtrer par modèle");
        barre.add(cmbMarqueRecherche);
        barre.add(cmbModeleRecherche);
        cmbDisponibilite.setVisible(false);
        barre.add(cmbDisponibilite);
        barre.add(btnChercher);
        barre.add(btnEditer);
        barre.add(btnSupprimerSelection);
        barre.add(btnTout);

        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        table.setToolTipText("Ctrl-click (or Cmd-click on Mac) to select multiple rows.");
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int count = table.getSelectedRowCount();
                btnSupprimerSelection.setText(count > 0 ? "Supprimer (" + count + ")" : "Supprimer la sélection");
                btnEditer.setEnabled(count == 1);
            }
        });
        btnEditer.setEnabled(false);
        cmbTypeRecherche.addActionListener(e -> rechercher());
        cmbMarqueRecherche.addActionListener(e -> {
            if (miseAJourFiltresCatalogue) return;
            actualiserOptionsModelesRecherche();
            refreshVue();
        });
        cmbModeleRecherche.addActionListener(e -> { if (!miseAJourFiltresCatalogue) refreshVue(); });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDURE));
        scroll.getViewport().setBackground(CARTE);
        centre.add(barre, BorderLayout.NORTH);
        centre.add(scroll, BorderLayout.CENTER);
        return centre;
    }

    private JButton bouton(String texte, Color couleur) {
        JButton b = new JButton(texte) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(getModel().isPressed() ? couleur.darker() : getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 11, 11);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        b.setBackground(couleur);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(2, 6, 2, 6));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 10, 32));
        return b;
    }

    private void appliquerStyleChamp(JComponent champ) {
        StyleChamps.appliquer(champ);
    }

    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int radius;
        RoundedBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public Insets getBorderInsets(Component c) { return new Insets(5, 8, 5, 8); }
        @Override public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(5, 8, 5, 8);
            return insets;
        }
        @Override public void paintBorder(Component c, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g.dispose();
        }
    }

    private static class CustomSelect<T> extends JComboBox<T> {
        CustomSelect() { super(); style(); }
        CustomSelect(T[] values) { super(values); style(); }

        private void style() {
            setUI(new BasicComboBoxUI() {
                @Override protected JButton createArrowButton() {
                    JButton arrow = new JButton("▾") {
                        @Override protected void paintComponent(Graphics graphics) {
                            Graphics2D g = (Graphics2D) graphics.create();
                            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g.setColor(Theme.CARTE);
                            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                            g.setColor(Theme.BORDURE);
                            g.drawLine(0, 5, 0, getHeight() - 5);
                            g.dispose();
                            super.paintComponent(graphics);
                        }
                    };
                    arrow.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    arrow.setForeground(Theme.TEXTE);
                    arrow.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                    arrow.setContentAreaFilled(false);
                    arrow.setFocusPainted(false);
                    arrow.setOpaque(false);
                    return arrow;
                }
            });
            setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean selected, boolean focus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                    label.setBorder(new EmptyBorder(5, 9, 5, 9));
                    label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    label.setForeground(selected ? Color.WHITE : Theme.TEXTE);
                    label.setBackground(selected ? Theme.ROSE : Theme.CARTE);
                    return label;
                }
            });
            setBackground(Theme.CARTE);
            setOpaque(false);
            setFocusable(true);
            setMaximumRowCount(8);
            setPreferredSize(new Dimension(150, 34));
            setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(Theme.BORDURE, 10), new EmptyBorder(2, 8, 2, 4)));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.CARTE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class FiltreDateSlash extends DocumentFilter {
        private final JTextField field;
        FiltreDateSlash(JTextField field) { this.field = field; }
        @Override public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs) throws BadLocationException {
            replace(fb, offset, 0, text, attrs);
        }
        @Override public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String old = fb.getDocument().getText(0, fb.getDocument().getLength());
            String inserted = text == null ? "" : text;
            String raw = old.substring(0, offset) + inserted + old.substring(offset + length);
            int caretDigits = digits(raw.substring(0, Math.min(raw.length(), offset + inserted.length())));
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < raw.length(); i++) if (Character.isDigit(raw.charAt(i)) && digits.length() < 8) digits.append(raw.charAt(i));
            String formatted = digits.length() > 4
                    ? digits.substring(0, 2) + "/" + digits.substring(2, 4) + "/" + digits.substring(4)
                    : digits.length() >= 4 ? digits.substring(0, 2) + "/" + digits.substring(2, 4) + "/"
                    : digits.length() >= 2 ? digits.substring(0, 2) + "/" + digits.substring(2) : digits.toString();
            fb.replace(0, fb.getDocument().getLength(), formatted, attrs);
            final int caret = Math.min(formatted.length(), caretDigits + (caretDigits >= 2 ? 1 : 0) + (caretDigits >= 4 ? 1 : 0));
            SwingUtilities.invokeLater(() -> field.setCaretPosition(Math.min(caret, field.getDocument().getLength())));
        }
        private int digits(String value) {
            int count = 0;
            for (int i = 0; i < value.length(); i++) if (Character.isDigit(value.charAt(i))) count++;
            return count;
        }
    }

    private void configurerTable() {
        table.setRowHeight(28);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modele);
        sorter.setComparator(4, (a, b) -> Double.compare(((Number) a).doubleValue(), ((Number) b).doubleValue()));
        sorter.setComparator(6, this::comparerDatesTable);
        sorter.setComparator(7, this::comparerDatesTable);
        table.setRowSorter(sorter);
        table.getTableHeader().setToolTipText("Cliquez pour trier; cliquez à nouveau pour inverser l'ordre.");
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(CARTE);
        table.setGridColor(Theme.estSombre() ? BORDURE : new Color(240, 230, 240));
        table.setSelectionBackground(new Color(237, 147, 177));
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        int[] largeurs = {105, 72, 72, 60, 90, 72, 100, 100};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }

        table.getTableHeader().setBackground(PRUNE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));

        DefaultTableCellRenderer rendu = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                    boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 6, 0, 6));
                if (!sel) {
                    // fond de la ligne : normal, orange clair (bientôt) ou rouge clair (dépassé)
                    int pire = Math.max(statutCellule(t, row, 6), statutCellule(t, row, 7));
                    Color fond = row % 2 == 0 ? CARTE : LIGNE_ALT;
                    if (pire == Vehicule.BIENTOT) {
                        fond = Theme.estSombre() ? new Color(95, 70, 25) : new Color(255, 240, 214);
                    } else if (pire == Vehicule.DEPASSE) {
                        fond = Theme.estSombre() ? new Color(100, 35, 40) : new Color(255, 225, 225);
                    }
                    setBackground(fond);
                    setForeground(TEXTE);
                }
                if (col == 5) {
                    setHorizontalAlignment(CENTER);
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (!sel) setForeground(Boolean.TRUE.equals(val) ? MENTHE : new Color(220, 80, 80));
                } else if (col == 6 || col == 7) {
                    setHorizontalAlignment(CENTER);
                    int st = statutCellule(t, row, col);
                    if (st != Vehicule.OK) {
                        setFont(getFont().deriveFont(Font.BOLD));
                        if (!sel) {
                            // la date concernée ressort en orange ou en rouge
                            setBackground(st == Vehicule.BIENTOT ? DORE : new Color(200, 60, 60));
                            setForeground(Color.WHITE);
                        }
                    }
                } else {
                    setHorizontalAlignment(LEFT);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, rendu);
        table.setDefaultRenderer(Number.class, rendu);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirFormulaire();
        });
        modele.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 5) {
                int row = e.getFirstRow();
                if (row >= 0 && row < modele.getRowCount()) enregistrerDisponibilite(row);
            }
        });
    }

    private int comparerDatesTable(Object a, Object b) {
        LocalDate dateA = lireDateTexte(a), dateB = lireDateTexte(b);
        if (dateA == null && dateB == null) return 0;
        if (dateA == null) return 1;
        if (dateB == null) return -1;
        return dateA.compareTo(dateB);
    }

    // =====================================================
    //                       ACTIONS
    // =====================================================
    private void ajouter() {
        try {
            service.ajouter(lireFormulaire());
            charger(null);
            vider();
            JOptionPane.showMessageDialog(this, "Véhicule ajouté.");
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void modifier() {
        try {
            service.modifier(lireFormulaire());
            charger(null);
            JOptionPane.showMessageDialog(this, "Véhicule modifié.");
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule dans le tableau.");
            return;
        }
        ligne = table.convertRowIndexToModel(ligne);
        String immat = (String) modele.getValueAt(ligne, 0);
        if (JOptionPane.showConfirmDialog(this, "Supprimer " + immat + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                service.supprimer(immat);
                refreshVue();
                vider();
            } catch (Exception ex) {
                erreur(ex);
            }
        }
    }

    private void changerDisponibilite() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule dans le tableau.");
            return;
        }
        try {
            ligne = table.convertRowIndexToModel(ligne);
            String immat = (String) modele.getValueAt(ligne, 0);
            Vehicule v = service.rechercher(immat);
            if (v != null) {
                v.setDisponible(!v.estDisponible());
                service.modifier(v);
                charger(null);
            }
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private Vehicule vehiculeSelectionne() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un véhicule.");
            return null;
        }
        try {
            row = table.convertRowIndexToModel(row);
            return service.rechercher(String.valueOf(modele.getValueAt(row, 0)));
        } catch (SQLException ex) {
            erreur(ex);
            return null;
        }
    }

    private void ouvrirFormulaire(Vehicule existant) {
        vider();
        chargerCatalogues();
        if (cmbMarque.getItemCount() == 0 && existant instanceof Camion) {
            JOptionPane.showMessageDialog(this, "Créez d'abord une marque et un modèle dans Marques et modèles.", "Catalogue vide", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (existant != null) {
            txtImmat.setText(existant.getImmatriculation());
            txtImmat.setEditable(false);
            cmbMarque.setSelectedItem(existant.getMarque());
            actualiserModelesFormulaire(existant.getmodele());
            cmbModele.setSelectedItem(existant.getmodele());
            cmbType.setSelectedItem(existant instanceof Voiture ? "Voiture" : "Camion");
            txtSpecifique.setText(existant instanceof Voiture
                    ? String.valueOf(((Voiture) existant).getnombrePlaces())
                    : String.valueOf(((Camion) existant).getcapaciteChargement()));
            chkDispo.setSelected(existant.estDisponible());
            txtAssurance.setText(formater(existant.getDateAssurance()));
            txtControle.setText(formater(existant.getDateControle()));
        } else {
            txtImmat.setEditable(true);
        }
        majLibelle();
        JDialog dialog = new JDialog(this, existant == null ? "Ajouter un véhicule" : "Modifier le véhicule", true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARTE);
        form.setBorder(new EmptyBorder(20, 22, 16, 22));
        Map<JComponent, JLabel> errors = new LinkedHashMap<>();
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(0, 6, 0, 6);
        int row = 0;
        addFormPair(form, g, row++, groupField("Immatriculation", txtImmat, errors), groupField("Type de véhicule", cmbType, errors));
        JPanel brandSelector = comboWithAdd(cmbMarque, () -> ajouterMarqueDepuisForm(dialog));
        JPanel modelSelector = comboWithAdd(cmbModele, () -> ajouterModeleDepuisForm(dialog));
        JPanel brandField = groupField("Marque · facultative pour une voiture", brandSelector, errors);
        JPanel modelField = groupField("Modèle · requis si une marque est choisie", modelSelector, errors);
        errors.put(cmbMarque, errors.get(brandSelector));
        errors.put(cmbModele, errors.get(modelSelector));
        addFormPair(form, g, row++, brandField, modelField);
        JPanel specificField = groupField(lblSpecifique.getText(), txtSpecifique, errors);
        labelChampSpecifique = (JLabel) specificField.getComponent(0);
        addFormPair(form, g, row++, specificField, groupField("Disponibilité", chkDispo, errors));
        addFormPair(form, g, row++, groupField("Assurance · jj/mm/aaaa", txtAssurance, errors), groupField("Contrôle technique · jj/mm/aaaa", txtControle, errors));
        JLabel hint = new JLabel("Dates facultatives · Le format se complète automatiquement");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(GRIS);
        g.gridx = 0; g.gridy = row; g.gridwidth = 2; g.insets = new Insets(10, 6, 0, 6);
        form.add(hint, g);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        actions.setBackground(CARTE);
        JButton cancel = bouton("Annuler", GRIS);
        JButton save = bouton("Enregistrer", MENTHE);
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            clearFormErrors(errors);
            try {
                Vehicule vehicle = lireFormulaire();
                if (existant == null) service.ajouter(vehicle);
                else service.modifier(vehicle);
                dialog.dispose();
                refreshVue();
            } catch (Exception ex) {
                showFormError(errors, ex);
            }
        });
        actions.add(cancel);
        actions.add(save);
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CARTE);
        content.add(form, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(620, dialog.getPreferredSize().height));
        dialog.setLocationRelativeTo(this);
        dialog.getRootPane().setDefaultButton(save);
        dialog.setVisible(true);
        txtImmat.setEditable(true);
    }

    private JPanel groupField(String title, JComponent component, Map<JComponent, JLabel> errors) {
        JPanel group = new JPanel(new BorderLayout(0, 4));
        group.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXTE);
        JLabel error = new JLabel(" ");
        error.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        error.setForeground(new Color(190, 55, 65));
        errors.put(component, error);
        group.add(label, BorderLayout.NORTH);
        group.add(component, BorderLayout.CENTER);
        group.add(error, BorderLayout.SOUTH);
        return group;
    }

    private JPanel comboWithAdd(JComboBox<String> combo, Runnable addAction) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        JButton add = bouton("+", MENTHE);
        add.setPreferredSize(new Dimension(38, 32));
        add.addActionListener(e -> addAction.run());
        row.add(combo, BorderLayout.CENTER);
        row.add(add, BorderLayout.EAST);
        return row;
    }

    private void addFormPair(JPanel parent, GridBagConstraints g, int row, JComponent left, JComponent right) {
        g.gridy = row; g.gridwidth = 1; g.gridx = 0; g.weightx = 1; g.insets = new Insets(5, 6, 5, 6); parent.add(left, g);
        g.gridx = 1; parent.add(right, g);
    }

    private void clearFormErrors(Map<JComponent, JLabel> errors) {
        for (Map.Entry<JComponent, JLabel> entry : errors.entrySet()) {
            if (entry.getValue() != null) entry.getValue().setText(" ");
            if (!(entry.getKey() instanceof JPanel)) appliquerStyleChamp(entry.getKey());
        }
    }

    private void showFormError(Map<JComponent, JLabel> errors, Exception ex) {
        String message = ex.getMessage() == null ? "Vérifiez les informations saisies." : ex.getMessage();
        String lower = message.toLowerCase();
        JComponent target = txtImmat;
        if (lower.contains("marque")) target = cmbMarque;
        else if (lower.contains("modèle") || lower.contains("modele")) target = cmbModele;
        else if (lower.contains("place") || lower.contains("capacité") || lower.contains("capacite")) target = txtSpecifique;
        else if (lower.contains("assurance")) target = txtAssurance;
        else if (lower.contains("contrôle") || lower.contains("controle")) target = txtControle;
        else if (lower.contains("date")) target = txtAssurance;
        JLabel label = errors.get(target);
        if (label == null) label = errors.get(txtImmat);
        if (label != null) label.setText(message.replace('\n', ' '));
        target.setBorder(new RoundedBorder(new Color(190, 55, 65), 10));
        target.requestFocusInWindow();
    }

    private void ajouterMarqueDepuisForm(JDialog dialog) {
        String nom = demanderTexte(dialog, "Nouvelle marque", "Nom de la marque", "");
        if (nom == null) return;
        try { service.ajouterMarque(nom); chargerMarquesCombo(nom.trim()); }
        catch (Exception ex) { JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Marque", JOptionPane.ERROR_MESSAGE); }
    }

    private void ajouterModeleDepuisForm(JDialog dialog) {
        String marque = (String) cmbMarque.getSelectedItem();
        if (marque == null || marque.trim().isEmpty()) { JOptionPane.showMessageDialog(dialog, "Ajoutez ou choisissez une marque d'abord."); return; }
        String nom = demanderTexte(dialog, "Nouveau modèle", "Nom du modèle pour " + marque, "");
        if (nom == null) return;
        try { service.ajouterModele(marque, nom); actualiserModelesFormulaire(nom.trim()); }
        catch (Exception ex) { JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Modèle", JOptionPane.ERROR_MESSAGE); }
    }

    private void chargerMarquesCombo(String selection) {
        try {
            cmbMarque.removeAllItems();
            for (String marque : service.listerMarques()) cmbMarque.addItem(marque);
            if (selection != null && containsComboItem(cmbMarque, selection)) cmbMarque.setSelectedItem(selection);
            else if (cmbMarque.getItemCount() > 0) cmbMarque.setSelectedIndex(0);
        } catch (SQLException ex) { erreur(ex); }
    }

    private boolean containsComboItem(JComboBox<String> combo, String value) {
        for (int i = 0; i < combo.getItemCount(); i++) if (value.equals(combo.getItemAt(i))) return true;
        return false;
    }

    private void enregistrerDisponibilite(int row) {
        try {
            String immat = String.valueOf(modele.getValueAt(row, 0));
            Vehicule v = service.rechercher(immat);
            if (v == null) return;
            v.setDisponible(Boolean.TRUE.equals(modele.getValueAt(row, 5)));
            service.modifier(v);
            majResume();
        } catch (Exception ex) {
            erreur(ex);
            charger(null);
        }
    }

    private void refreshVue() {
        if (!txtRecherche.getText().trim().isEmpty()) rechercher();
        else {
            try { charger(scoperListe(sourceCourante.obtenir())); } catch (Exception ex) { erreur(ex); }
        }
    }

    private void rechercher() {
        try {
            List<Vehicule> found = service.rechercherParMotCle(txtRecherche.getText().trim());
            charger(scoperListe(found));
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private boolean correspondVue(Vehicule v) {
        Object type = cmbTypeRecherche.getSelectedItem();
        if ("Voitures".equals(type) && !(v instanceof Voiture)) return false;
        if ("Camions".equals(type) && !(v instanceof Camion)) return false;
        String marqueFiltre = (String) cmbMarqueRecherche.getSelectedItem();
        if ("(Sans marque)".equals(marqueFiltre)) {
            if (v.getMarque() != null && !v.getMarque().trim().isEmpty()) return false;
        } else if (marqueFiltre != null && !"Toutes les marques".equals(marqueFiltre)
                && !marqueFiltre.equals(v.getMarque())) return false;
        String modeleFiltre = (String) cmbModeleRecherche.getSelectedItem();
        if ("(Sans modèle)".equals(modeleFiltre)) {
            if (v.getmodele() != null && !v.getmodele().trim().isEmpty()) return false;
        } else if (modeleFiltre != null && !"Tous les modèles".equals(modeleFiltre)
                && !modeleFiltre.equals(v.getmodele())) return false;
        switch (vueCourante) {
            case "cars": return v instanceof Voiture;
            case "trucks": return v instanceof Camion;
            case "availability":
                if (cmbDisponibilite.getSelectedIndex() == 1) return v.estDisponible();
                if (cmbDisponibilite.getSelectedIndex() == 2) return !v.estDisponible();
                return true;
            default: return true;
        }
    }

    private List<Vehicule> scoperListe(List<Vehicule> list) {
        list.removeIf(v -> !correspondVue(v));
        return list;
    }

    private void chargerFiltresCatalogue() {
        try {
            miseAJourFiltresCatalogue = true;
            String selection = (String) cmbMarqueRecherche.getSelectedItem();
            cmbMarqueRecherche.removeAllItems();
            cmbMarqueRecherche.addItem("Toutes les marques");
            cmbMarqueRecherche.addItem("(Sans marque)");
            for (String marque : service.listerMarques()) cmbMarqueRecherche.addItem(marque);
            if (selection != null && containsComboItem(cmbMarqueRecherche, selection)) cmbMarqueRecherche.setSelectedItem(selection);
            else cmbMarqueRecherche.setSelectedIndex(0);
            actualiserOptionsModelesRecherche();
        } catch (SQLException ex) {
            erreur(ex);
        } finally {
            miseAJourFiltresCatalogue = false;
        }
    }

    private void actualiserOptionsModelesRecherche() {
        boolean etaitEnMaj = miseAJourFiltresCatalogue;
        miseAJourFiltresCatalogue = true;
        try {
            String selection = (String) cmbModeleRecherche.getSelectedItem();
            cmbModeleRecherche.removeAllItems();
            cmbModeleRecherche.addItem("Tous les modèles");
            cmbModeleRecherche.addItem("(Sans modèle)");
            String marque = (String) cmbMarqueRecherche.getSelectedItem();
            if (marque != null && !"Toutes les marques".equals(marque) && !"(Sans marque)".equals(marque)) {
                for (String nomModele : service.listerModeles(marque)) cmbModeleRecherche.addItem(nomModele);
            } else if ("Toutes les marques".equals(marque)) {
                java.util.Set<String> modeles = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
                for (Vehicule vehicule : service.lister()) {
                    if (vehicule.getmodele() != null && !vehicule.getmodele().trim().isEmpty()) modeles.add(vehicule.getmodele());
                }
                for (String nomModele : modeles) cmbModeleRecherche.addItem(nomModele);
            }
            if (selection != null && containsComboItem(cmbModeleRecherche, selection)) cmbModeleRecherche.setSelectedItem(selection);
            else cmbModeleRecherche.setSelectedIndex(0);
        } catch (SQLException ex) {
            erreur(ex);
        } finally {
            miseAJourFiltresCatalogue = etaitEnMaj;
        }
    }

    private void supprimerSelection() {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un ou plusieurs véhicules."); return; }
        List<String> immats = new ArrayList<>();
        for (int row : rows) {
            int modelRow = table.convertRowIndexToModel(row);
            immats.add(String.valueOf(modele.getValueAt(modelRow, 0)));
        }
        String message = rows.length == 1 ? "Supprimer le véhicule sélectionné ?" : "Supprimer les " + rows.length + " véhicules sélectionnés ?";
        if (JOptionPane.showConfirmDialog(this, message, "Confirmer la suppression", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            service.supprimer(immats);
            refreshVue();
        } catch (Exception ex) { erreur(ex); }
    }

    private void filtrer() {
        try {
            switch (cmbFiltre.getSelectedIndex()) {
                case 1: charger(service.listerVoitures()); break;
                case 2: charger(service.listerCamions()); break;
                case 3: charger(service.listerParDisponibilite(true)); break;
                case 4: charger(service.listerParDisponibilite(false)); break;
                default: charger(null);
            }
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void afficherTout() {
        refreshVue();
    }

    private interface Source { List<Vehicule> obtenir() throws SQLException; }

    private void afficher(Source s) {
        try {
            charger(s.obtenir());
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    // Change de mode (clair <-> sombre) en recréant la fenêtre avec les nouvelles couleurs
    private void basculerTheme() {
        Theme.basculer();
        dispose();
        new FenetrePrincipale().setVisible(true);
    }

    private void quitter() {
        if (JOptionPane.showConfirmDialog(this, "Voulez-vous quitter l'application ?",
                "Quitter", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // =====================================================
    //                        OUTILS
    // =====================================================
    private Vehicule lireFormulaire() {
        String immat = txtImmat.getText().trim();
        String marque = cmbMarque.getSelectedItem() == null ? null : cmbMarque.getSelectedItem().toString().trim();
        String mod = cmbModele.getSelectedItem() == null ? "" : cmbModele.getSelectedItem().toString().trim();
        boolean dispo = chkDispo.isSelected();
        String valeur = txtSpecifique.getText().trim().replace(',', '.');
        LocalDate assurance = lireChampDate(txtAssurance, "l'assurance");
        LocalDate controle = lireChampDate(txtControle, "le contrôle technique");

        Vehicule v;
        if (cmbType.getSelectedItem().equals("Voiture")) {
            try {
                v = new Voiture(immat, marque, mod, dispo, Integer.parseInt(valeur));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Le nombre de places doit être un entier.");
            }
        } else {
            try {
                v = new Camion(immat, marque, mod, dispo, Double.parseDouble(valeur));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La capacité doit être un nombre.");
            }
        }
        v.setDateAssurance(assurance);
        v.setDateControle(controle);
        return v;
    }

    // Champ vide : pas de date (null). Sinon la date doit être au format jj/mm/aaaa.
    private LocalDate lireChampDate(JTextField champ, String nom) {
        String s = champ.getText().trim();
        if (s.isEmpty()) return null;
        try {
            return LocalDate.parse(s, FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide pour " + nom
                    + ".\nFormat attendu : jj/mm/aaaa (exemple : 15/12/2026)");
        }
    }

    // Lit une date affichée dans le tableau (texte vide ou invalide : null)
    private LocalDate lireDateTexte(Object val) {
        if (val == null) return null;
        String s = val.toString().trim();
        if (s.isEmpty()) return null;
        try {
            return LocalDate.parse(s, FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private int statutCellule(JTable t, int row, int col) {
        return Vehicule.statut(lireDateTexte(t.getValueAt(row, col)));
    }

    private String formater(LocalDate d) {
        return d == null ? "" : FMT.format(d);
    }

    private void remplirFormulaire() {
        int l = table.getSelectedRow();
        if (l < 0) return;
        l = table.convertRowIndexToModel(l);
        txtImmat.setText((String) modele.getValueAt(l, 0));
        cmbMarque.setSelectedItem((String) modele.getValueAt(l, 1));
        actualiserModelesFormulaire((String) modele.getValueAt(l, 2));
        cmbModele.setSelectedItem((String) modele.getValueAt(l, 2));
        cmbType.setSelectedItem(modele.getValueAt(l, 3));
        txtSpecifique.setText(String.valueOf(modele.getValueAt(l, 4)));
        chkDispo.setSelected(Boolean.TRUE.equals(modele.getValueAt(l, 5)));
        txtAssurance.setText(String.valueOf(modele.getValueAt(l, 6)));
        txtControle.setText(String.valueOf(modele.getValueAt(l, 7)));
    }

    private void majLibelle() {
        lblSpecifique.setText(cmbType.getSelectedItem().equals("Voiture")
                ? "Nombre de places" : "Capacité de chargement (t)");
        if (labelChampSpecifique != null) labelChampSpecifique.setText(lblSpecifique.getText());
    }

    private void vider() {
        txtImmat.setText("");
        if (cmbMarque.getItemCount() > 0) cmbMarque.setSelectedIndex(0);
        actualiserModelesFormulaire(null);
        if (cmbModele.getItemCount() > 0) cmbModele.setSelectedIndex(0);
        txtSpecifique.setText("");
        txtAssurance.setText("");
        txtControle.setText("");
        chkDispo.setSelected(true);
        table.clearSelection();
    }

    private String initiales(String nom) {
        return nom == null || nom.trim().isEmpty() ? "?" : nom.trim().substring(0, 1).toUpperCase();
    }

    // liste == null : recharge tous les véhicules
    private void charger(List<Vehicule> liste) {
        try {
            if (liste == null) liste = service.lister();
            vehiculesCourants = new ArrayList<>(liste);
            modele.setRowCount(0);
            for (Vehicule v : liste) {
                if (v instanceof Voiture) {
                    modele.addRow(new Object[]{v.getImmatriculation(), v.getMarque(), v.getmodele(),
                        "Voiture", ((Voiture) v).getnombrePlaces(), v.estDisponible(),
                        formater(v.getDateAssurance()), formater(v.getDateControle())});
                } else if (v instanceof Camion) {
                    modele.addRow(new Object[]{v.getImmatriculation(), v.getMarque(), v.getmodele(),
                        "Camion", ((Camion) v).getcapaciteChargement(), v.estDisponible(),
                        formater(v.getDateAssurance()), formater(v.getDateControle())});
                }
            }
            majResume();
        } catch (SQLException ex) {
            erreur(ex);
        }
    }

    private void majResume() {
        try {
            List<Vehicule> all = service.lister();
            int cars = 0, trucks = 0, available = 0, unavailable = 0;
            for (Vehicule v : all) {
                if (v instanceof Voiture) cars++;
                if (v instanceof Camion) trucks++;
                if (v.estDisponible()) available++; else unavailable++;
            }
            lblVoitures.setText("Voitures : " + cars);
            lblCamions.setText("Camions : " + trucks);
            lblDispos.setText("Disponibles : " + available);
            lblAlertes.setText("Échéances : " + service.compterAlertes());
            lblTotal.setText(String.valueOf(all.size()));
            majGraphiques(all);
        } catch (SQLException ex) { erreur(ex); }
    }

    private void majGraphiques(List<Vehicule> all) {
        int cars = 0, trucks = 0, available = 0, unavailable = 0;
        for (Vehicule v : all) {
            if (v instanceof Voiture) cars++;
            if (v instanceof Camion) trucks++;
            if (v.estDisponible()) available++; else unavailable++;
        }
        graphiquesDashboard.removeAll();
        graphiquesDashboard.add(new BarChart("Répartition du parc", new String[]{"Voitures", "Camions"}, new int[]{cars, trucks}, new Color[]{ROSE, PRUNE}));
        graphiquesDashboard.add(new BarChart("Disponibilité", new String[]{"Disponibles", "Indisponibles"}, new int[]{available, unavailable}, new Color[]{MENTHE, DORE}));
        graphiquesDashboard.revalidate();
        graphiquesDashboard.repaint();
    }

    // =====================================================
    //            ALERTES ASSURANCE / CONTROLE TECHNIQUE
    // =====================================================
    private String texteAlerte(String nom, LocalDate d) {
        int st = Vehicule.statut(d);
        if (st == Vehicule.DEPASSE) {
            return nom + " : échéance dépassée (" + FMT.format(d) + ")";
        }
        if (st == Vehicule.BIENTOT) {
            long jours = ChronoUnit.DAYS.between(LocalDate.now(), d);
            return nom + " : échéance le " + FMT.format(d) + " (dans " + jours + " jour(s))";
        }
        return null;
    }

    private void alerteDemarrage() {
        if (alerteAffichee) return;
        alerteAffichee = true;
        try {
            StringBuilder sb = new StringBuilder();
            int n = 0;
            for (Vehicule v : service.lister()) {
                String a = texteAlerte("Assurance", v.getDateAssurance());
                String c = texteAlerte("Contrôle technique", v.getDateControle());
                if (a == null && c == null) continue;
                n++;
                if (n <= 8) {
                    sb.append("\n\n").append(v.getImmatriculation()).append("  (")
                      .append(v.getMarque()).append(" ").append(v.getmodele()).append(")");
                    if (a != null) sb.append("\n   - ").append(a);
                    if (c != null) sb.append("\n   - ").append(c);
                }
            }
            if (n > 0) {
                if (n > 8) sb.append("\n\n... et ").append(n - 8).append(" autre(s) véhicule(s).");
                JOptionPane.showMessageDialog(this, n + " véhicule(s) à surveiller :" + sb,
                        "Alertes", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            erreur(ex);
        }
    }

    private void erreur(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private static class CatalogueList extends JList<String> {
        private final String emptyMessage;

        CatalogueList(String emptyMessage) {
            super(new DefaultListModel<>());
            this.emptyMessage = emptyMessage;
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getModel().getSize() != 0) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g.setColor(Theme.GRIS);
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(emptyMessage, Math.max(12, (getWidth() - metrics.stringWidth(emptyMessage)) / 2), getHeight() / 2);
            g.dispose();
        }
    }

    private class BarChart extends JPanel {
        private final String titre;
        private final String[] labels;
        private final int[] valeurs;
        private final Color[] couleurs;

        BarChart(String titre, String[] labels, int[] valeurs, Color[] couleurs) {
            this.titre = titre;
            this.labels = labels;
            this.valeurs = valeurs;
            this.couleurs = couleurs;
            setBackground(CARTE);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDURE), new EmptyBorder(12, 14, 12, 14)));
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.setColor(TEXTE);
            g.drawString(titre, 14, 22);
            int max = Math.max(1, Math.max(valeurs[0], valeurs[1]));
            int left = 14, barX = 115, right = getWidth() - 24;
            int availableWidth = Math.max(30, right - barX);
            for (int i = 0; i < labels.length; i++) {
                int y = 52 + i * 48;
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g.setColor(TEXTE);
                g.drawString(labels[i], left, y + 12);
                g.setColor(Theme.estSombre() ? new Color(70, 62, 78) : new Color(244, 238, 245));
                g.fillRoundRect(barX, y, availableWidth, 18, 9, 9);
                int width = valeurs[i] == 0 ? 0 : Math.max(8, availableWidth * valeurs[i] / max);
                g.setColor(couleurs[i]);
                g.fillRoundRect(barX, y, width, 18, 9, 9);
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.setColor(TEXTE);
                g.drawString(String.valueOf(valeurs[i]), Math.min(barX + width + 7, right - 5), y + 14);
            }
            g.dispose();
        }
    }

    // =====================================================
    //            PANNEAU AVEC LA PHOTO (BANNIERE)
    // =====================================================
    private static class Banniere extends JPanel {
        private Image img;

        Banniere() {
            URL url = FenetrePrincipale.class.getResource("/images/banniere.png");
            if (url != null) {
                img = new ImageIcon(url).getImage();
            } else {
                File f = new File("images/banniere.png");
                if (f.exists()) img = new ImageIcon(f.getPath()).getImage();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setPaint(new GradientPaint(0, 0, Theme.PRUNE_FONCE, getWidth(), 0, Theme.PRUNE));
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (img != null) {
                int h = getHeight();
                int w = img.getWidth(null) * h / img.getHeight(null);
                g2.drawImage(img, getWidth() - w, 0, w, h, null);
            }
            g2.setColor(ROSE);
            g2.fillRect(0, getHeight() - 4, getWidth(), 4);
            g2.dispose();
        }
    }

    // Le programme démarre maintenant par la fenêtre de connexion
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // on garde l'apparence par défaut
        }
        SwingUtilities.invokeLater(() -> new FenetreConnexion().setVisible(true));
    }
}
