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
            {"Tiroir", "Drawer"},
        {"Montre 1", "Watch 1"}, {"Montre 2", "Watch 2"},
        {"Duel de montres", "Watch duel"}, {"Créer le duel", "Create duel"},
        {"⚔ Duel", "⚔ Duel"}, {"Jours portés", "Days worn"},
        {"Part de la période", "Share of period"}, {"Prix d’achat", "Purchase price"},
        {"Dernier porté", "Last worn"}, {"jamais", "never"},
        {"Montre remontée à fond : TOP départ, ou saisis jour et heure. Quand elle s’arrête, TOP arrêt sur le test en cours.", "Fully wound watch: TOP start, or enter day and time. When it stops, TOP stop on the running test."},
        {"Jour de départ (JJ/MM/AAAA)", "Start day (DD/MM/YYYY)"},
        {"Heure de départ (HH:MM)", "Start time (HH:MM)"},
        {"TOP départ, remontée à fond", "TOP start, fully wound"},
        {"Départ à l’heure saisie", "Start at entered time"},
        {"Jour ou heure illisible", "Unreadable day or time"},
        {"Heure illisible, format HH:MM", "Unreadable time, HH:MM format"},
        {"Tests en cours et historique", "Running tests and history"},
        {"Aucun test pour l’instant.", "No test yet."},
        {"TOP arrêt, elle s’est arrêtée", "TOP stop, it has stopped"},
            {"Données locales illisibles : copie de secours conservée, importe ta sauvegarde pour restaurer.", "Local data unreadable: a backup copy was kept, import your backup to restore."}, {"Calendrier", "Calendar"}, {"Stats", "Stats"},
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
            {"Liste", "List"}, {"Ton tiroir est vide", "Your drawer is empty"},
            {"Ajoute ta première montre : marque et modèle suffisent, le reste quand tu veux.",
             "Add your first watch: brand and model are enough, the rest whenever you like."},
            {"＋  Ajouter une montre", "＋  Add a watch"},
            {"Ajoute d’abord une montre au tiroir", "Add a watch to the drawer first"},
            {"Montres du jour", "Watches of the day"}, {"Enregistrer", "Save"},
            {"Fermer", "Close"}, {"Annuler", "Cancel"},
            {"‹  Tiroir", "‹  Drawer"}, {"‹  Calendrier", "‹  Calendar"},
            {"‹  Retour", "‹  Back"},
            {"Possédée", "Owned"}, {"Prêt-test", "Loan / test"}, {"Vendue", "Sold"}, {"Automatique", "Automatic"}, {"Manuelle", "Manual"},
            {"Quartz", "Quartz"}, {"Solaire", "Solar"}, {"À définir", "To define"},
            {"Diamètre", "Diameter"}, {"Cornes à cornes", "Lug to lug"},
            {"Épaisseur", "Thickness"}, {"Entrecorne", "Lug width"}, {"Étanchéité", "Water resistance"}, {"Étanchéité (ex. 100 m / 10 ATM)", "Water resistance (e.g. 100 m / 10 ATM)"}, {"Année/édition", "Year/edition"},
            {"Mouvement", "Movement"}, {"Portés", "Wears"}, {"Porté", "Worn"},
            {"Réserve de marche", "Power reserve"}, {"Calibre", "Calibre"},
            {"Type", "Type"}, {"Nationalité", "Nationality"},
            {"TYPE", "TYPE"}, {"Thème", "Theme"}, {"Sombre", "Dark"}, {"Clair", "Light"},
            {"Blanc naturel", "Natural white"}, {"Coquille d’œuf", "Eggshell"},
            {"MATIÈRE", "MATERIAL"}, {"Afficher", "Show"}, {"Boîte", "Box"},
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
            {"Jamais portées d’abord, puis pas portées depuis le plus longtemps.",
             "Never worn first, then not worn for the longest."},
            {"Aucune montre au tiroir.", "No watch in the drawer."},
            {"Pilote", "Pilot"}, {"Autre", "Other"},
            {"Coût par porté sur la période", "Cost per wear in the period"},
            {"Renseigne un prix d’achat sur les fiches pour voir le classement.",
             "Add a purchase price on the watch pages to see the ranking."},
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
            {"Modifier la fiche", "Edit details"},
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
            {"Cornes à cornes (mm)", "Lug to lug (mm)"},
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
            {"Semaine", "Week"}, {"Mois", "Month"}, {"Perso", "Custom"}, {"Période perso", "Custom period"}, {"Du (JJ/MM/AAAA)", "From (DD/MM/YYYY)"}, {"Au (JJ/MM/AAAA)", "To (DD/MM/YYYY)"}, {"Jusqu’à aujourd’hui", "Up to today"}, {"Activé, la fin avance d’un jour chaque jour, sans action. La période est sauvegardée jusqu’à nouvelle saisie.", "When on, the end moves forward one day each day, no action needed. The period is saved until you change it."}, {"Date invalide", "Invalid date"}, {"Choisir la période", "Choose the period"}, {"Modifier", "Edit"}, {"Année", "Year"}, {"Tout", "All"},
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
            {"Toutes les boîtes", "All boxes"}, {"Tous les tags", "All tags"}, {"Tous", "All"}, {"Toutes les marques", "All brands"}, {"Toutes les nationalités", "All nationalities"}, {"Type (optionnel, ex. Dress)", "Type (optional, e.g. Dress)"}, {"Exporte tes données en JSON. Tes photos ne sont pas sauvegardées dans l’appli, pour la garder légère.", "Export your data in JSON. Your photos are not saved in the app, to keep it lightweight."}, {"Date d’achat", "Purchase date"}, {"Prix d’achat", "Purchase price"},
            {"Date de vente", "Sale date"}, {"Prix de vente", "Sale price"},
            {"Retour prêt/test", "Loan/test return"}, {"N° de série", "Serial no."},
            {"Calibre", "Calibre"}, {"Réserve (h)", "Reserve (h)"},
            {"Autre type", "Other type"}, {"Diamètre (mm)", "Diameter (mm)"},
            {"Cornes à cornes (mm)", "Lug to lug (mm)"},
            {"Épaisseur (mm)", "Thickness (mm)"}, {"Entrecorne (mm)", "Lug width (mm)"},
            {"Achat / vente", "Purchase / sale"}, {"Dates importantes", "Key dates"},
            {"Photos du jour", "Day photos"}, {"Tags et notes", "Tags and notes"},
            {"Rotation", "Rotation"}, {"Stats affichées", "Stats shown"}, {"Mini fiche", "Mini sheet"}, {"Ouvrir la fiche", "Open sheet"}, {"Copper", "Copper"}, {"＋ Créer une stat", "＋ Create stat"}, {"Créer une stat", "Create a stat"}, {"Nom de ma stat", "My stat name"}, {"Mesure", "Measure"}, {"Calcul", "Calculation"}, {"Ma stat", "My stat"}, {"Mesures", "Measures"}, {"Tes montres en chiffres", "Your watches in numbers"}, {"Précision et réserve de marche", "Accuracy and power reserve"}, {"Test de réserve de marche", "Power reserve test"}, {"Glisse la poignée à gauche pour organiser l’ordre d’affichage.", "Drag the handle on the left to organise the display order."}, {"Par mouvement", "By movement"}, {"Coût par porté", "Cost per wear"},
            {"Calculé depuis ton journal de porté, sans saisie en plus.",
             "Computed from your wear journal, no extra input."},
            {"Pas encore de porté sur la période", "No wear logged in this period yet"},
            {"Renseigne la montre du jour dans le tiroir ou le calendrier, et les stats se construiront toutes seules.",
             "Log today's watch in the drawer or the calendar, and the stats will build themselves."},
            {"Par mouvement", "By movement"},
            {"Par taille de boitier", "By case size"},
            {"Le diamètre que tu portes vraiment.", "The diameter you actually wear."},
            {"Moins de 37 mm", "Under 37 mm"}, {"37 à 39,9 mm", "37 to 39.9 mm"},
            {"40 mm et +", "40 mm and up"}, {"Jamais", "Never"},
            {"Jamais portée", "Never worn"},
            {"Apparence", "Appearance"}, {"Havane", "Havana"}, {"Charbon", "Charcoal"}, {"Bleu nuit", "Midnight blue"},
            {"Vert bouteille", "Bottle green"}, {"Textes, cases et menu grandissent ensemble.",
             "Text, tiles and menu grow together."},
            {"Langue", "Language"}, {"Système", "System"},
            {"100 % local, 100 % privé", "100% local, 100% private"},
            {"Aucun compte, aucun cloud, aucune permission réseau. Ta collection, tes numéros de série et ton journal de porté restent sur ce téléphone. Les photos et factures sont référencées depuis ta galerie et tes fichiers, jamais copiées.",
             "No account, no cloud, no network permission. Your collection, serial numbers and wear journal stay on this phone. Photos and invoices are referenced from your gallery and files, never copied."},
            {"Sauvegarde", "Backup"}, {"Sauvegarde automatique", "Automatic backup"}, {"Quotidienne", "Daily"}, {"Hebdo", "Weekly"}, {"Écrite dans le dossier de l’appli sur le téléphone, sans permission. L’export manuel reste la copie à garder ailleurs.", "Written to the app folder on the phone, no permission needed. Manual export remains the copy to keep elsewhere."},
            {"Exporter la sauvegarde", "Export backup"},
            {"Importer une sauvegarde", "Import backup"},
            {"Importer une sauvegarde ?", "Import a backup?"},
            {"Elle remplacera la collection et le journal actuels de ce téléphone.",
             "It will replace the current collection and journal on this phone."},
            {"Choisir le fichier", "Choose file"}, {"À propos", "About"},
            {"Ton tiroir à montres, ton journal de porté, tes papiers.\n",
             "Your watch drawer, your wear journal, your papers.\n"},
            {"Photo du jour liée, sans copie", "Daily photo linked, no copy"},
            {"Document lié, sans copie", "Document linked, no copy"},
            {"Sauvegarde exportée", "Backup exported"},
            {"Import impossible : fichier illisible", "Import failed: unreadable file"},
            {"Portée aujourd’hui", "Worn today"}, {"Portée hier", "Worn yesterday"},
            {"Elles prennent la poussière", "Gathering dust"},
            {"Plus longue série", "Longest streak"}, {"Duo favori", "Favourite duo"},
            {"Le plus de jours d’affilée avec la même montre principale du jour, sur la période.", "The most days in a row with the same main watch of the day, over the period."},
            {"Je participe", "I’m in"}, {"Pas cette fois", "Not this time"},
            {"✔  Je participe", "✔  I’m in"}, {"✖  Pas cette fois", "✖  Not this time"},
            {"Rappel du jour", "Today’s reminder"},
            {"✔ si tu participes, ✖ si tu passes. Touche à nouveau pour effacer.", "✔ if you join in, ✖ if you pass. Tap again to clear."},
            {"Les deux montres portées ensemble le plus souvent, sur la période.", "The two watches worn together most often, over the period."},
            {"Aucun jour à deux montres sur la période.", "No two-watch day in the period."},
            {"PAPIER", "PAPER"},
        {"Mois précédent", "Previous month"}, {"Mois suivant", "Next month"},
        {"Semaine précédente", "Previous week"}, {"Semaine suivante", "Next week"},
        {"POLICE", "FONT"},
        {"Garamond", "Garamond"},
        {"Inter", "Inter"}, {"Fermer", "Close"},
        {"Watch Drawer 1.8.5 · Your collection, enhanced\nToucher pour rejouer l’animation et lire le manifesto.", "Watch Drawer 1.8.5 · Your collection, enhanced\nTap to replay the animation and read the manifesto."},
        {"Créateur : Vincent, passionné d’horlogerie, non-développeur. Application codée par une IA exécutant sa vision, testée version après version sur sa propre collection.", "Creator: Vincent, watch enthusiast, non-developer. App coded by an AI executing his vision, tested version after version on his own collection."},
        {"Langage : Java natif Android, aucune dépendance. Polices EB Garamond et Inter, SIL Open Font License 1.1, licences incluses dans l’appli.", "Language: native Android Java, no dependencies. EB Garamond and Inter fonts, SIL Open Font License 1.1, licences included in the app."},
        {"100 % local, 100 % privé. Ta collection est privée. Elle vit sur ton téléphone, pas dans un cloud. Zéro permission, aucun compte, aucun tracking, aucune publicité. Tes montres, ton journal de porté, tes papiers, dans un tiroir qui n’appartient qu’à toi. Libre et open source (GPL-3.0).", "100% local, 100% private. Your collection is private. It lives on your phone, not in a cloud. Zero permissions, no account, no tracking, no ads. Your watches, your wear journal, your papers, in a drawer that belongs only to you. Free and open source (GPL-3.0)."},

        {"Fond en thème sombre, encre et cadres en thème clair.", "Background in dark theme, ink and frames in light theme."},
        {"Fond en thème clair, secondaire en thème sombre.", "Background in light theme, secondary in dark theme."},
        {"Part des journées sur la période", "Share of days over the period"},

        {"Porter", "Wear"}, {"Types (combinables)", "Types (combinable)"},
        {"Squelette", "Skeleton"}, {"aucune mesure", "no measurement"},
        {"1 point, à vérifier", "1 point, to check"},
        {"Reviens dans un jour ou plus, inscris l’heure affichée et tape TOP au passage exact.", "Come back in a day or more, enter the displayed time and tap TOP at the exact moment."},
        {"Les points actuels restent dans l’historique. Le prochain point repartira d’une série neuve.", "Current points stay in the history. The next point will start a fresh series."},
        {"Allemagne", "Germany"}, {"Argentine", "Argentina"}, {"Australie", "Australia"},
        {"Autriche", "Austria"}, {"Belgique", "Belgium"}, {"Brésil", "Brazil"}, {"Chine", "China"},
        {"Corée du Sud", "South Korea"}, {"Danemark", "Denmark"}, {"Espagne", "Spain"},
        {"États-Unis", "United States"}, {"Finlande", "Finland"}, {"Inde", "India"},
        {"Irlande", "Ireland"}, {"Italie", "Italy"}, {"Japon", "Japan"}, {"Mexique", "Mexico"},
        {"Norvège", "Norway"}, {"Nouvelle-Zélande", "New Zealand"}, {"Pays-Bas", "Netherlands"},
        {"Pologne", "Poland"}, {"Royaume-Uni", "United Kingdom"}, {"Russie", "Russia"},
        {"Singapour", "Singapore"}, {"Suède", "Sweden"}, {"Suisse", "Switzerland"},
        {"Taïwan", "Taiwan"}, {"Thaïlande", "Thailand"}, {"Turquie", "Turkey"},
        {"Émirats arabes unis", "United Arab Emirates"},

        {"Précision", "Accuracy"}, {"‹  Précision", "‹  Accuracy"},
        {"Identité", "Identity"}, {"Tags et notes", "Tags and notes"},
        {"Aucun tag pour cette montre.", "No tag for this watch."},
        {"Nationalités (séparées par ; ex. Royaume-Uni;Suisse)", "Nationalities (separated by ; e.g. United Kingdom;Switzerland)"},
        {"Au coffre/prêtée", "In safe / loaned"}, {"Vendue/perdue", "Sold / lost"},
        {"Autre type (séparés par ; ou ,)", "Other type (separated by ; or ,)"},
        {"Tags (au kilomètre, séparés par ; ou , ex. titanium;solaire)", "Tags (as many as you like, separated by ; or , e.g. titanium;solar)"},
        {"Diamètre ou largeur x hauteur (mm, ex. 34x42)", "Diameter or width x height (mm, e.g. 34x42)"},
        {"Date de vente (JJ/MM/AAAA)", "Sale date (DD/MM/YYYY)"},
        {"Prix de vente (€)", "Sale price (€)"}, {"Acheteur", "Buyer"},
        {"Dimensions", "Dimensions"},
        {"Tous les tags", "All tags"}, {"Filtre par tag", "Filter by tag"}, {"ET", "AND"}, {"OU", "OR"}, {"ET : tous les tags sélectionnés. OU : au moins un.", "AND: all selected tags. OR: at least one."}, {"Effacer", "Clear"}, {"Appliquer", "Apply"}, {"Rien avec ce filtre", "Nothing with this filter"}, {"Proportion de la journée", "Share of the day"},
        {"Par pas de 5 %. Les suivantes se rééquilibrent pour rester à 100 %.", "In 5% steps. The following ones rebalance to stay at 100%."},
        {"＋ Tags du jour", "＋ Today's tags"}, {"Tags du jour", "Today's tags"},
        {"Repris des tags de la montre, ajustables pour ce jour seulement.", "Taken from the watch's tags, adjustable for this day only."},
        {"Nouveaux tags, ex. lume;pluie;bureau", "New tags, e.g. lume;rain;office"},
        {"Par tag", "By tag"}, {"Journées pondérées portant chaque tag sur la période.", "Weighted days carrying each tag over the period."},
        {"Sans rappel", "No reminder"}, {"Supprimer le tag", "Delete tag"},
        {"Lundi", "Monday"}, {"Mardi", "Tuesday"}, {"Mercredi", "Wednesday"}, {"Jeudi", "Thursday"},
        {"Vendredi", "Friday"}, {"Samedi", "Saturday"}, {"Dimanche", "Sunday"},
        {"Matin", "Morning"}, {"Soir", "Evening"}, {"matin", "morning"}, {"soir", "evening"},
        {"Précision longue durée", "Long-term accuracy"}, {"Heure réelle", "Real time"},
        {"Pour régler ta montre à la seconde, ici même.", "To set your watch to the second, right here."},
        {"Nouveau point TOP", "New TOP point"}, {"Montre concernée", "Watch"},
        {"Aucune montre", "No watch"}, {"Date affichée (JJ/MM/AAAA)", "Displayed date (DD/MM/YYYY)"},
        {"Heure affichée par la montre (HH:MM:SS)", "Time displayed by the watch (HH:MM:SS)"},
        {"Note (portée, repos cadran en haut…)", "Note (worn, resting dial up…)"},
        {"Date illisible, format JJ/MM/AAAA", "Unreadable date, format DD/MM/YYYY"},
        {"Heure illisible, format HH:MM:SS", "Unreadable time, format HH:MM:SS"},
        {"Par montre", "By watch"}, {"Dérive de la série", "Series drift"},
        {"Point de départ enregistré", "Starting point saved"},
        {"Nouveau point de départ", "New starting point"}, {"Nouveau point", "New point"},
        {"Point enregistré", "Point saved"}, {"Points de la série", "Series points"},
        {"Supprimer le dernier point", "Delete last point"},
        {"Remise à l’heure · nouvelle série", "Reset time · new series"},
        {"Nouvelle série ?", "New series?"}, {"Le prochain point repartira d’une série neuve.", "The next point will start a fresh series."},
        {"Nouvelle série", "New series"}, {"Tags et rappels", "Tags and reminders"},
        {"Ajouter le tag", "Add tag"}, {"Écris un tag d’abord", "Write a tag first"},
        {"Nouveaux tags, ex. TitaniumTuesday;lume", "New tags, e.g. TitaniumTuesday;lume"},
        {"Rappel du matin", "Morning reminder"}, {"Rappel du soir", "Evening reminder"},
        {"Activé", "On"}, {"Désactivé", "Off"}, {"Enregistrer les heures", "Save times"},
        {"Rappels enregistrés", "Reminders saved"}, {"Montre sans nom", "Unnamed watch"},
        {"Prix d’achat divisé par les portés de la période, plafonné au prix d’achat. Meilleur en haut, pire en bas.", "Purchase price divided by wears in the period, capped at the purchase price. Best at the top, worst at the bottom."},
        {"Choisis la montre, inscris l’heure qu’elle va afficher, puis tape TOP au passage exact. La mesure ira dans ses stats.", "Choose the watch, enter the time it is about to display, then tap TOP at the exact moment. The measurement goes into its stats."},
        {"Inscris l’heure que la montre va afficher, puis tape TOP au moment exact où elle l’affiche. Le temps écoulé entre les points est calculé automatiquement.", "Enter the time the watch is about to display, then tap TOP at the exact moment it shows it. Elapsed time between points is computed automatically."},
        {"Banque de hashtags : #titanium, #solaire, #lume… Touche un tag pour lui donner un jour de rappel, ex. Titanium Tuesday. Rappel local sur l’accueil, aucune notification.", "Hashtag bank: #titanium, #solar, #lume… Tap a tag to give it a reminder day and moment, e.g. Titanium Tuesday. Local home-screen reminder, no notification."},
        {"Aucun tag pour l’instant. Ajoute-en un ci-dessous, ou depuis la fiche d’une montre.", "No tag yet. Add one below, or from a watch page."},
        {"Exporte collection, journal, nom et tous tes réglages en un fichier JSON, photos exceptées. Les liens vers photos et documents pointent vers ce téléphone : sur un autre appareil, il faudra les relier.", "Export collection, journal, name and all your settings as a JSON file, photos excepted. Photo and document links point to this phone: on another device, they will need relinking."},
        {"Précision longue durée par points de synchronisation, sans micro.\\n", "Long-term accuracy by synchronisation points, no microphone.\\n"},
        {"Coche les montres portées. La proportion de chacune se règle ensuite dans la fiche du jour, quand la journée est connue.", "Tick the watches worn. Each one's share is set afterwards in the day sheet, once the day is known."},
        {"La fiche et son historique de porté seront retirés du tiroir. Tes photos et documents d’origine ne sont pas touchés.", "The page and its wear history will be removed from the drawer. Your original photos and documents are untouched."},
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
        out = out.replaceAll("^Filtre par tag · ([0-9]+) \\((ET|OU)\\)$", "Filter by tag · $1 ($2)");
        out = out.replace("(ET)", "(AND)").replace("(OU)", "(OR)");
        out = out.replace("→ aujourd’hui  ·  Modifier", "→ today  ·  Edit");
        out = out.replace("  ·  Modifier", "  ·  Edit");

        out = out.replaceAll("([0-9.]+) jours", "$1 days");
        out = out.replaceAll("^([0-9]+) % de la journée$", "$1% of the day");
        out = out.replace(" · Sans boîte", " · No box");
        out = out.replaceAll("^([0-9]+)\\. Montre (.+)$", "$1. Watch $2");
        out = out.replaceAll("^(#[^ ]+) · (lun|mar|mer|jeu|ven|sam|dim)\\. (matin|soir)$", "$1 · $2 $3");
        out = out.replace(" · lun morning", " · Mon morning").replace(" · mar morning", " · Tue morning")
                .replace(" · mer morning", " · Wed morning").replace(" · jeu morning", " · Thu morning")
                .replace(" · ven morning", " · Fri morning").replace(" · sam morning", " · Sat morning")
                .replace(" · dim morning", " · Sun morning")
                .replace(" · lun evening", " · Mon evening").replace(" · mar evening", " · Tue evening")
                .replace(" · mer evening", " · Wed evening").replace(" · jeu evening", " · Thu evening")
                .replace(" · ven evening", " · Fri evening").replace(" · sam evening", " · Sat evening")
                .replace(" · dim evening", " · Sun evening");
        out = out.replace("Watch Drawer alpha ", "Watch Drawer ");
        out = out.replace("Ton tiroir à montres, ton journal de porté, tes papiers.", "Your watch drawer, your wear journal, your papers.");
        out = out.replace("Précision longue durée par points de synchronisation, sans micro.", "Long-term accuracy by synchronisation points, no microphone.");
        out = out.replace("Police EB Garamond, SIL Open Font License 1.1, licence incluse dans l’appli.", "EB Garamond font, SIL Open Font License 1.1, licence included in the app.");
        out = out.replace("Possédée", "Owned").replace("Automatique", "Automatic")
                .replace("Manuelle", "Manual").replace("Solaire", "Solar")
                .replace("Vendue/perdue", "Sold / lost").replace("Au coffre/prêtée", "In safe / loaned")
                .replace("Prêt/test", "Loan/test");

        out = out.replaceAll("^Aujourd’hui, c’est le jour du #(.+)$", "Today is #$1 day");
        out = out.replaceAll("^Part des journées sur la période \\(([0-9.]+) jour\\(s\\) pondérés selon la proportion de chaque montre\\)\\.$", "Share of days over the period ($1 weighted day(s), by each watch's share).");
        out = out.replaceAll("^Mécanique : (.+) \\(dont ([0-9.]+) auto, ([0-9.]+) manuelle\\)$", "Mechanical: $1 (incl. $2 auto, $3 manual)");
        out = out.replaceAll("^Quartz : (.+) \\(dont ([0-9.]+) solaire\\)$", "Quartz: $1 (incl. $2 solar)");
        out = out.replaceAll("([0-9.]+) jour\\(s\\)", "$1 day(s)");
        out = out.replaceAll("([0-9.]+) montre\\(s\\)", "$1 watch(es)");
        out = out.replace(" / porté", " / wear");
        out = out.replaceAll("^(.+) — ([0-9.]+) day\\(s\\) · ([0-9.]+) watch\\(es\\)(.*)$", "$1 — $2 day(s) · $3 watch(es)$4");
        out = out.replaceAll("^Tags du jour : (.+)$", "Today's tags: $1");
        out = out.replaceAll("^Rien avec #(.+)$", "Nothing with #$1");
        out = out.replaceAll("^(.+) · rappel programmé$", "$1 · programmed reminder");
        out = out.replaceAll("^(.+) · jour de rappel$", "$1 · reminder day");
        out = out.replaceAll("^Matin · (.+)$", "Morning · $1");
        out = out.replaceAll("^Soir · (.+)$", "Evening · $1");
        out = out.replaceAll("^([0-9]+) rappel\\(s\\) · matin (.+) · soir (.+)$", "$1 reminder(s) · morning $2 · evening $3");
        out = out.replaceAll("^Point enregistré pour (.+)$", "Point saved for $1");
        out = out.replaceAll("^Séries précédentes : ([0-9]+) point\\(s\\) conservé\\(s\\) dans l’historique et l’export\\.$", "Previous series: $1 point(s) kept in history and export.");
        out = out.replaceAll("^Sur ([0-9.]+) jour\\(s\\), ([0-9]+) point\\(s\\)\\. Dernier intervalle : (.+)\\.$", "Over $1 day(s), $2 point(s). Last interval: $3.");
        out = out.replace(" · écart ", " · offset ");
        out = out.replaceAll("([+-][0-9.]+) s / jour", "$1 s / day");
        out = out.replaceAll("^Date de vente : (.+)$", "Sale date: $1");
        out = out.replaceAll("^Prix de vente : (.+)$", "Sale price: $1");
        out = out.replaceAll("^Fin de garantie : (.+)$", "Warranty end: $1");
        out = out.replaceAll("^Acheteur : (.+)$", "Buyer: $1");
        out = out.replace(" · Précision : ", " · Accuracy: ");
        out = out.replaceAll("^([0-9]+) · (.+?) · (Best|Worst) — ([0-9.]+) day\\(s\\) · (.+) / wear$", "$1 · $2 · $3 — $4 day(s) · $5 / wear");
        out = out.replaceAll("^(.+) — ([0-9]+) jour\\(s\\) d’affilée · (.+)$", "$1 — $2 day(s) in a row · $3");
        out = out.replaceAll("^ — ([0-9]+) jour\\(s\\) ensemble$", " — $1 day(s) together");
        out = out.replaceAll("^Égalité entre ([0-9]+) séries\\.$", "Tie between $1 streaks.");
        out = out.replaceAll("^Égalité entre ([0-9]+) duos\\.$", "Tie between $1 duos.");
        out = out.replaceAll("^Duel : (.+) vs (.+)$", "Duel: $1 vs $2");
        out = out.replaceAll("^([0-9.]+) j$", "$1 d");
        out = out.replaceAll("^il y a ([0-9]+) j$", "$1 d ago");
        out = out.replaceAll("^Score : (.+) ([0-9]+) · (.+) ([0-9]+) · égalités ([0-9]+)$", "Score: $1 $2 · $3 $4 · draws $5");
        out = out.replaceAll("^Décompte lancé pour (.+)$", "Countdown started for $1");
        out = out.replaceAll("^Réserve mesurée : (.+)$", "Measured reserve: $1");
        out = out.replace(" — en cours, ", " — running, ");
        out = out.replace(" · annoncée ", " · announced ");
        out = out.replaceAll("^Départ (.+)$", "Start $1");
        out = out.replace(" · arrêt ", " · stop ");
        return out;
    }
}
