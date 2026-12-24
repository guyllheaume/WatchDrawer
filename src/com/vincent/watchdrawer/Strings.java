package com.vincent.watchdrawer;

import java.util.HashMap;
import java.util.Map;

/**
 * Traduction FR -> EN de l'interface. Les données restent stockées en français
 * (statuts, mouvements) ; seul l'affichage est traduit.
 * Correspondances exactes d'abord, puis motifs pour les chaînes dynamiques.
 */
final class Strings {
    private static final Map<String, String> EN = new HashMap<>();
    static {
        String[][] pairs = {
            {"Tiroir", "Drawer"}, {"Calendrier", "Calendar"}, {"Stats", "Stats"},
            {"Réglages", "Settings"}, {"Bonjour", "Good morning"}, {"Bonsoir", "Good evening"}, {"Bonne nuit", "Good night"},
            {"Profil", "Profile"}, {"Nom d’utilisateur", "Username"},
            {"Pour le Bonjour, Bonsoir ou Bonne nuit de l’accueil. Vide = salutation seule.", "For the Good morning, Good evening or Good night on the home screen. Empty = greeting only."},
            {"Ton prénom ou pseudo", "Your first name or nickname"},
            {"Enregistrer le nom", "Save name"}, {"Nom enregistré", "Name saved"},
            {"MONTRE DU JOUR", "WATCH OF THE DAY"},
            {"Photo du jour à ajouter depuis la fiche du jour", "Add today's photo from the day sheet"},
            {"Aujourd’hui, tu portes…", "Today, you're wearing…"},
            {"Choisis la ou les montres du jour, le calendrier et les stats suivront tout seuls.",
             "Pick today's watch or watches; the calendar and stats will follow."},
            {"Choisir la montre du jour", "Choose today's watch"},
            {"2 / ligne", "2 / row"}, {"3 / ligne", "3 / row"}, {"4 / ligne", "4 / row"},
            {"Liste", "List"}, {"Ton tiroir est vide", "Your drawer is empty"},
            {"Ajoute ta première montre : marque et modèle suffisent, le reste quand tu veux.",
             "Add your first watch: brand and model are enough, the rest whenever you like."},
            {"＋  Ajouter une montre", "＋  Add a watch"},
            {"Ajoute d’abord une montre au tiroir", "Add a watch to the drawer first"},
            {"Montres du jour", "Watches of the day"}, {"Enregistrer", "Save"},
            {"Fermer", "Close"}, {"Annuler", "Cancel"},
            {"‹  Tiroir", "‹  Drawer"}, {"‹  Calendrier", "‹  Calendar"},
            {"‹  Retour", "‹  Back"},
            {"Possédée", "Owned"}, {"Prêt-test", "Loan / test"}, {"Prêt / test", "Loan / test"},
            {"Vendue", "Sold"}, {"Automatique", "Automatic"}, {"Manuelle", "Manual"},
            {"Quartz", "Quartz"}, {"Solaire", "Solar"}, {"À définir", "To define"},
            {"Diamètre", "Diameter"}, {"Cornes à cornes", "Lug to lug"},
            {"Épaisseur", "Thickness"}, {"Entrecorne", "Lug width"},
            {"Mouvement", "Movement"}, {"Portés", "Wears"}, {"Porté", "Worn"},
            {"Réserve de marche", "Power reserve"}, {"Calibre", "Calibre"},
            {"Type", "Type"}, {"Nationalité", "Nationality"},
            {"TYPE", "TYPE"}, {"NATIONALITÉ", "NATIONALITY"},
            {"Thème", "Theme"}, {"Sombre", "Dark"}, {"Clair", "Light"},
            {"FOND CLAIR", "LIGHT BACKGROUND"},
            {"Blanc naturel", "Natural white"}, {"Coquille d’œuf", "Eggshell"},
            {"ENCRE ET CADRES", "INK AND FRAMES"}, {"MATIÈRE", "MATERIAL"}, {"SECONDAIRE", "SECONDARY"}, {"FOND SOMBRE", "DARK BACKGROUND"},
            {"Afficher", "Show"}, {"Liste", "List"}, {"Boîte", "Box"},
            {"Glisse un affichage pour le rapprocher de ton pouce.",
             "Drag a view to bring it closer to your thumb."},
            {"Sans boîte", "No box"}, {"Nouvelle boîte", "New box"},
            {"＋  Nouvelle boîte", "＋  New box"}, {"＋ Nouvelle boîte…", "＋ New box…"},
            {"Nom de la boîte", "Box name"}, {"Créer", "Create"},
            {"Une montre n’appartient qu’à une boîte à la fois.",
             "A watch belongs to only one box at a time."},
            {"Donne un nom à la boîte", "Give the box a name"},
            {"Aucune montre rangée pour l’instant.", "No watch stored yet."},
            {"Cette boîte est vide", "This box is empty"},
            {"Ajoute des montres de ta collection, elles quitteront leur boîte actuelle.",
             "Add watches from your collection; they will leave their current box."},
            {"Créer la photo de famille", "Create the family photo"},
            {"Ajouter / retirer des montres", "Add / remove watches"},
            {"Renommer la boîte", "Rename box"}, {"Supprimer la boîte", "Delete box"},
            {"Ses montres passeront en Sans boîte. L’historique de porté et de boîtes est conservé.",
             "Its watches will move to No box. Wear and box history is kept."},
            {"Montres sans boîte", "Watches with no box"},
            {"Photo de famille enregistrée", "Family photo saved"},
            {"Par boîte", "By box"}, {"Boîte supprimée", "Deleted box"},
            {"Portés de la période, attribués à la boîte de la montre le jour porté. Un déplacement compte à partir de sa date.",
             "Wears in the period, attributed to the watch’s box on the day worn. A move counts from its date."},
            {"Crée une boîte dans le tiroir, vue Boîte.", "Create a box in the drawer, Box view."},
            {"Laissées-pour-compte", "Left behind"},
            {"Jamais portées d’abord, puis pas portées depuis le plus longtemps.",
             "Never worn first, then not worn for the longest."},
            {"Aucune montre au tiroir.", "No watch in the drawer."},
            {"Non renseigné", "Not set"}, {"Pilote", "Pilot"}, {"Autre", "Other"},
            {"Type personnalisé", "Custom type"},
            {"RÉSERVE DE MARCHE", "POWER RESERVE"}, {"CALIBRE", "CALIBRE"},
            {"Coût par porté sur la période", "Cost per wear in the period"},
            {"Prix d’achat divisé par les portés de la période. Meilleur en haut, pire en bas.",
             "Purchase price divided by wears in the period. Best at the top, worst at the bottom."},
            {"Renseigne un prix d’achat sur les fiches pour voir le classement.",
             "Add a purchase price on the watch pages to see the ranking."},
            {"DIAMÈTRE", "DIAMETER"}, {"CORNES À CORNES", "LUG TO LUG"},
            {"ÉPAISSEUR", "THICKNESS"}, {"ENTRECORNE", "LUG WIDTH"},
            {"MOUVEMENT", "MOVEMENT"}, {"PORTÉS", "WEARS"},
            {"Coût par porté : dès le premier porté renseigné.",
             "Cost per wear: from the first logged wear."},
            {"Dates importantes", "Important dates"},
            {"Renseigne retour de prêt, fin de garantie ou prochaine révision dans « Modifier la fiche » : elles apparaîtront ici, avec l’anniversaire d’achat.",
             "Fill in loan return, warranty end or next service under “Edit details”: they will show here, along with the purchase anniversary."},
            {"Retour de prêt / test", "Loan / test return"},
            {"Fin de garantie", "Warranty end"}, {"Prochaine révision", "Next service"},
            {"Photos du jour", "Daily photos"},
            {"Aucune photo du jour pour cette montre. Ajoute-en depuis la fiche d’une journée du calendrier.",
             "No daily photo for this watch yet. Add one from a day sheet in the calendar."},
            {"Achat & papiers", "Purchase & papers"}, {"Notes", "Notes"},
            {"Ouvrir le document lié", "Open linked document"},
            {"Lier facture / document (sans copie)", "Link invoice / document (no copy)"},
            {"Remplacer le document lié", "Replace linked document"},
            {"Porter aujourd’hui", "Wear today"}, {"Modifier la fiche", "Edit details"},
            {"Document introuvable : il a peut-être été déplacé",
             "Document not found: it may have been moved"},
            {"Nouvelle montre", "New watch"},
            {"Marque et modèle suffisent. Tout le reste est optionnel et modifiable.",
             "Brand and model are enough. Everything else is optional and editable."},
            {"Lier une photo depuis la galerie (sans copie)", "Link a photo from the gallery (no copy)"},
            {"Remplacer la photo liée", "Replace linked photo"},
            {"Marque", "Brand"}, {"Modèle", "Model"}, {"Référence", "Reference"},
            {"Statut", "Status"}, {"Type de mouvement", "Movement type"},
            {"Calibre / mouvement (texte libre)", "Calibre / movement (free text)"},
            {"Réserve de marche (heures)", "Power reserve (hours)"},
            {"Type (champ libre)", "Type (free text)"},
            {"Nationalité (tape pour chercher)", "Nationality (type to search)"},
            {"Diamètre (mm)", "Diameter (mm)"}, {"Cornes à cornes (mm)", "Lug to lug (mm)"},
            {"Épaisseur (mm)", "Thickness (mm)"}, {"Entrecorne (mm)", "Lug width (mm)"},
            {"Date d’achat (JJ/MM/AAAA)", "Purchase date (DD/MM/YYYY)"},
            {"Prix d’achat (€)", "Purchase price (€)"}, {"Vendeur", "Seller"},
            {"Date de retour prêt/test (JJ/MM/AAAA)", "Loan/test return date (DD/MM/YYYY)"},
            {"Fin de garantie (JJ/MM/AAAA)", "Warranty end (DD/MM/YYYY)"},
            {"Prochaine révision (JJ/MM/AAAA)", "Next service (DD/MM/YYYY)"},
            {"Numéro de série (masqué sur la fiche)", "Serial number (hidden on the watch page)"},
            {"Donne au moins une marque ou un modèle", "Give at least a brand or a model"},
            {"Supprimer cette montre", "Delete this watch"}, {"Supprimer", "Delete"},
            {"Journal de porté", "Wear journal"}, {"Aujourd’hui", "Today"},
            {"Mois", "Month"}, {"Semaine", "Week"}, {"Année", "Year"}, {"Tout", "All"},
            {"Rien de renseigné", "Nothing logged"},
            {"Rien de renseigné ce jour-là", "Nothing logged that day"},
            {"Ajoute la ou les montres portées, plusieurs sont possibles.",
             "Add the watch or watches worn; several are possible."},
            {"Choisir les montres portées", "Choose the watches worn"},
            {"Pas encore de photo du jour pour cette montre", "No daily photo for this watch yet"},
            {"Photo du jour · référencée depuis ta galerie",
             "Daily photo · referenced from your gallery"},
            {"Photo du jour", "Daily photo"}, {"Changer la photo", "Change photo"},
            {"Fiche", "Details"}, {"Retirer de cette journée", "Remove from this day"},
            {"＋  Ajouter / changer les montres", "＋  Add / change watches"},
            {"Aujourd’hui · rien de renseigné", "Today · nothing logged"},
            {"Les photos du jour restent dans ta galerie : l’appli les référence, elle ne les copie pas.",
             "Daily photos stay in your gallery: the app references them, it does not copy them."},
            {"Fiche du jour", "Day sheet"}, {"Montres portées", "Watches worn"},
            {"Rotation", "Rotation"}, {"Ton mois en montres", "Your month in watches"},
            {"Calculé depuis ton journal de porté, sans saisie en plus.",
             "Computed from your wear journal, no extra input."},
            {"Pas encore de porté sur la période", "No wear logged in this period yet"},
            {"Renseigne la montre du jour dans le tiroir ou le calendrier, et les stats se construiront toutes seules.",
             "Log today's watch in the drawer or the calendar, and the stats will build themselves."},
            {"Quartz ou mécanique ?", "Quartz or mechanical?"},
            {"Par taille de boitier", "By case size"},
            {"Le diamètre que tu portes vraiment.", "The diameter you actually wear."},
            {"Moins de 37 mm", "Under 37 mm"}, {"37 à 39,9 mm", "37 to 39.9 mm"},
            {"40 mm et +", "40 mm and up"}, {"Jamais", "Never"},
            {"Jamais portée", "Never worn"},
            {"aucune montre au tiroir", "no watch in the drawer"},
            {"coût par porté : il baisse à chaque sortie",
             "cost per wear: it drops with every outing"},
            {"Apparence", "Appearance"}, {"FOND", "BACKGROUND"}, {"ACCENT", "ACCENT"},
            {"Havane", "Havana"}, {"Charbon", "Charcoal"}, {"Bleu nuit", "Midnight blue"},
            {"Vert bouteille", "Bottle green"}, {"Champagne", "Champagne"},
            {"Cuivre", "Copper"}, {"Turquoise", "Turquoise"}, {"Bordeaux", "Bordeaux"},
            {"Argent", "Silver"},
            {"Textes, cases et menu grandissent ensemble.",
             "Text, tiles and menu grow together."},
            {"PIÈCES PAR LIGNE", "WATCHES PER ROW"},
            {"Langue", "Language"}, {"Système", "System"},
            {"100 % local, 100 % privé", "100% local, 100% private"},
            {"Aucun compte, aucun cloud, aucune permission réseau. Ta collection, tes numéros de série et ton journal de porté restent sur ce téléphone. Les photos et factures sont référencées depuis ta galerie et tes fichiers, jamais copiées.",
             "No account, no cloud, no network permission. Your collection, serial numbers and wear journal stay on this phone. Photos and invoices are referenced from your gallery and files, never copied."},
            {"Sauvegarde", "Backup"},
            {"Exporte ta collection et ton journal en un fichier JSON. Les liens vers photos et documents pointent vers ce téléphone : sur un autre appareil, il faudra les relier.",
             "Export your collection and journal as a JSON file. Photo and document links point to this phone: on another device, they will need relinking."},
            {"Exporter la sauvegarde", "Export backup"},
            {"Importer une sauvegarde", "Import backup"},
            {"Importer une sauvegarde ?", "Import a backup?"},
            {"Elle remplacera la collection et le journal actuels de ce téléphone.",
             "It will replace the current collection and journal on this phone."},
            {"Choisir le fichier", "Choose file"}, {"À propos", "About"},
            {"Ton tiroir à montres, ton journal de porté, tes papiers.\n",
             "Your watch drawer, your wear journal, your papers.\n"},
            {"Prochaine étape envisagée : timegrapher basique en prototype séparé.",
             "Planned next step: a basic timegrapher as a separate prototype."},
            {"Photo du jour liée, sans copie", "Daily photo linked, no copy"},
            {"Document lié, sans copie", "Document linked, no copy"},
            {"Sauvegarde exportée", "Backup exported"},
            {"Import impossible : fichier illisible", "Import failed: unreadable file"},
            {"Portée aujourd’hui", "Worn today"}, {"Portée hier", "Worn yesterday"},
            {"Elles prennent la poussière", "Gathering dust"},
        {"PAPIER", "PAPER"},
        {"POLICE", "FONT"},
        {"À piètement", "Serif"}, {"Garamond", "Garamond"},
        {"Fond en thème sombre, encre et cadres en thème clair.", "Background in dark theme, ink and frames in light theme."},
        {"Fond en thème clair, secondaire en thème sombre.", "Background in light theme, secondary in dark theme."},
        {"Proportion de la journée, par pas de 5 %. Les suivantes se rééquilibrent pour rester à 100 %.", "Share of the day, in 5% steps. The following ones rebalance to stay at 100%."},
        {"Part des journées sur la période", "Share of days over the period"},
    };
        for (String[] p : pairs) EN.put(p[0], p[1]);
    }

    static String translate(String s) {
        if (s == null) return null;
        String exact = EN.get(s);
        if (exact != null) return exact;
        String out = s;
        // Motifs dynamiques, du plus spécifique au plus général.
        out = out.replaceAll("^Bonjour, (.+)$", "Good morning, $1");
        out = out.replaceAll("^Bonsoir, (.+)$", "Good evening, $1");
        out = out.replaceAll("^Bonne nuit, (.+)$", "Good night, $1");
        out = out.replaceAll("^(\\d+) pièces · (\\d+) prêts? en cours$",
                "$1 watches · $2 loan(s) in progress");
        out = out.replaceAll("^(\\d+) pièces$", "$1 watches");
        out = out.replaceAll("^MONTRES DU JOUR · (\\d+)$", "WATCHES OF THE DAY · $1");
        out = out.replaceAll("^(\\d+) photo\\(s\\) du jour · référencée\\(s\\) depuis ta galerie$",
                "$1 daily photo(s) · referenced from your gallery");
        out = out.replaceAll("^Il y a (\\d+) jours$", "$1 days ago");
        out = out.replace("Prêt / test · ", "Loan / test · ");
        out = out.replace(" · Automatique", " · Automatic");
        out = out.replace(" · Manuelle", " · Manual");
        out = out.replace(" · Solaire", " · Solar");
        out = out.replace(" · Prêt / test", " · Loan / test");
        out = out.replace(" · Vendue", " · Sold");
        out = out.replaceAll("^Cette semaine : (\\d+) · Ce mois : (\\d+) · Cette année : (\\d+)$",
                "This week: $1 · This month: $2 · This year: $3");
        out = out.replaceAll("^Total : (\\d+) portés? · (.+)$", "Total: $1 wear(s) · $2");
        out = out.replace("Worn today", "Worn today");
        out = out.replace("Portée aujourd’hui", "Worn today");
        out = out.replace("Portée hier", "Worn yesterday");
        out = out.replace("Jamais portée", "Never worn");
        out = out.replaceAll("^Coût par porté : (.+)$", "Cost per wear: $1");
        out = out.replaceAll("^Date d’achat : (.+)$", "Purchase date: $1");
        out = out.replaceAll("^Prix : (.+)$", "Price: $1");
        out = out.replaceAll("^Vendeur : (.+)$", "Seller: $1");
        out = out.replaceAll("^N° de série : (.+)$", "Serial no.: $1");
        out = out.replace("(toucher pour révéler)", "(tap to reveal)");
        out = out.replaceAll("^Ouvrir le document lié · (.+)$", "Open linked document · $1");
        out = out.replaceAll("^Anniversaire d’achat \\((\\d+) ans?\\) : (.+)$",
                "Purchase anniversary ($1 year(s)): $2");
        out = out.replace(" · aujourd’hui", " · today");
        out = out.replace(" · demain", " · tomorrow");
        out = out.replaceAll(" · dans (\\d+) jours$", " · in $1 days");
        out = out.replace(" · hier", " · yesterday");
        out = out.replaceAll(" · dépassée de (\\d+) jours$", " · $1 days overdue");
        out = out.replaceAll("^(\\d+) jours renseignés ce mois-ci$", "$1 days logged this month");
        out = out.replace("Glisse à gauche ou à droite pour changer de mois · touche un jour pour ouvrir sa fiche",
                "Swipe left or right to change month · tap a day to open its sheet");
        out = out.replace("Glisse à gauche ou à droite pour changer de semaine · touche un jour pour ouvrir sa fiche",
                "Swipe left or right to change week · tap a day to open its sheet");
        out = out.replaceAll("^Semaine du (.+)$", "Week of $1");
        out = out.replaceAll("^Aujourd’hui · (.+)$", "Today · $1");
        out = out.replaceAll("^Part des portés sur la période \\((\\d+) porté\\(s\\), plusieurs montres par jour possibles\\)\\.$",
                "Share of wears in the period ($1 wear(s), several watches per day possible).");
        out = out.replaceAll("^Mécanique : (.+) \\(dont (\\d+) auto, (\\d+) manuelle\\)$",
                "Mechanical: $1 (incl. $2 auto, $3 manual)");
        out = out.replaceAll("^Quartz : (.+) \\(dont (\\d+) solaire\\)$",
                "Quartz: $1 (incl. $2 solar)");
        out = out.replaceAll("^Type à définir : (.+) — précise le mouvement dans les fiches\\.$",
                "Type to define: $1 — set the movement on the watch pages.");
        out = out.replaceAll("^(\\d+) porté\\(s\\) sans diamètre renseigné\\.$",
                "$1 wear(s) with no diameter set.");
        out = out.replaceAll("^sans la (.+), la plus oubliée$", "without the $1, the most forgotten");
        out = out.replaceAll("^(.+), la plus oubliée$", "$1, the most forgotten");
        out = out.replaceAll("^sans porter la (.+)$", "without wearing the $1");
        out = out.replaceAll("^Zoom d’interface · (\\d+) %$", "Interface zoom · $1%");
        out = out.replaceAll("^(.+) portée aujourd’hui$", "$1 worn today");
        out = out.replaceAll("^Sauvegarde importée : (\\d+) montres$", "Backup imported: $1 watches");
        out = out.replaceAll("^Export impossible : (.+)$", "Export failed: $1");
        out = out.replaceAll("^Supprimer (.+) \\?$", "Delete $1?");
        out = out.replaceAll("^Portées le (.+)$", "Worn on $1");
        out = out.replaceAll("^Réf\\. (.+)$", "Ref. $1");
        out = out.replaceAll("^(\\d+) porté(s)?$", "$1 wear(s)");
        out = out.replaceAll("^(\\d+) · (.+?)( · (Meilleur|Pire))? — (\\d+) porté\\(s\\) · (.+) / porté$",
                "$1 · $2$3 — $5 wear(s) · $6 / wear");
        out = out.replace(" · Meilleur —", " · Best —");
        out = out.replace(" · Pire —", " · Worst —");
        out = out.replaceAll("^Boîte de (.+)$", "Box of $1");
        out = out.replaceAll("^Actuellement : (.+)\\. Le changement compte à partir d’aujourd’hui pour les stats\\.$",
                "Currently: $1. The change counts from today for stats.");
        out = out.replaceAll("^(.+) → Sans boîte$", "$1 → No box");
        out = out.replaceAll("^Boîte : Sans boîte · Déplacer$", "Box: No box · Move");
        out = out.replaceAll("^Boîte : (.+) · Déplacer$", "Box: $1 · Move");
        out = out.replaceAll("^(\\d+) montre\\(s\\)$", "$1 watch(es)");
        out = out.replaceAll("^(.+) — (\\d+) porté\\(s\\) · (\\d+) montre\\(s\\)(.*)$",
                "$1 — $2 wear(s) · $3 watch(es)$4");
        out = out.replace("Sans boîte —", "No box —");
        out = out.replace("Boîte supprimée —", "Deleted box —");
        out = out.replaceAll("^Supprimer (.+) \\?$", "Delete $1?");
        out = out.replaceAll("^Photo de famille impossible : (.+)$", "Family photo failed: $1");
        out = out.replaceAll("^(.+) — jamais portée · Sans boîte$", "$1 — never worn · No box");
        out = out.replaceAll("^(.+) — jamais portée · (.+)$", "$1 — never worn · $2");
        out = out.replaceAll("^(.+) — pas portée depuis (\\d+) j · Sans boîte$",
                "$1 — not worn for $2 d · No box");
        out = out.replaceAll("^(.+) — pas portée depuis (\\d+) j · (.+)$",
                "$1 — not worn for $2 d · $3");
        out = out.replaceAll("^Sans boîte — (.+), jamais portée(.*)$", "No box — $1, never worn$2");
        out = out.replaceAll("^(.+) — (.+), jamais portée · (\\d+) jamais portée\\(s\\)$",
                "$1 — $2, never worn · $3 never worn");
        out = out.replaceAll("^(.+) — (.+), pas portée depuis (\\d+) j · (\\d+) jamais portée\\(s\\)$",
                "$1 — $2, not worn for $3 d · $4 never worn");
        out = out.replaceAll("^(.+) — (.+), pas portée depuis (\\d+) j$",
                "$1 — $2, not worn for $3 d");
        out = out.replaceAll("^(.+) — aucune montre$", "$1 — no watch");
        out = out.replace("Mécanique ", "Mechanical ");
        return out;
    }
}
