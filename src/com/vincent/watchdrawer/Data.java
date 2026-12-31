package com.vincent.watchdrawer;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Watch Drawer — modèle local.
 * Tout vit sur le téléphone : SharedPreferences + JSON, aucune permission réseau.
 * Les photos et documents ne sont jamais copiés : on ne stocke que leur URI
 * (référence vers la galerie / les fichiers, permission persistante Android).
 */
final class Watch {
    String id = UUID.randomUUID().toString();
    String brand = "";
    String model = "";
    String reference = "";
    String yearEdition = "";
    String status = "Possédée";          // Possédée / Prêt-test / Vendue
    String movementType = "À définir";   // Automatique / Manuelle / Quartz / Solaire / À définir
    String calibre = "";
    String powerReserve = "";            // heures, texte libre ("56")
    String watchType = "";               // type/style, champ libre (GADA, dress…)
    String nationality = "";             // pays d’origine de la marque
    String boxId = "";                   // boîte actuelle, "" = sans boîte
    String diameter = "";                // mm, texte libre ("39,5")
    String lugToLug = "";
    String thickness = "";
    String lugWidth = "";
    String waterResistance = "";
    String purchaseDate = "";            // texte libre, ex. 12/03/2025
    String purchasePrice = "";           // euros, texte libre
    String seller = "";
    String saleDate = "";
    String salePrice = "";
    String buyer = "";
    String returnDate = "";     // retour de prêt/test, JJ/MM/AAAA
    String warrantyEnd = "";    // fin de garantie, JJ/MM/AAAA
    String serviceDate = "";    // prochaine révision, JJ/MM/AAAA
    String serial = "";
    String notes = "";
    String photoUri = "";                // référence galerie, jamais copiée
    float cropScale = 1f; float cropX = 0f; float cropY = 0f;
    String docUri = "";                  // facture / bon de prêt référencé
    String docName = "";
    final List<String> tags = new ArrayList<>(); // tags permanents, sans #
    final List<String> watchTypes = new ArrayList<>(); // types combinables
    final List<String> nationalities = new ArrayList<>(); // nationalités multiples

    String title() {
        String t = (brand + " " + model).trim();
        return t.isEmpty() ? "Montre sans nom" : t;
    }

    double diameterMm() { return parseNumber(diameter.split("[xX×]")[0]); }
    boolean countsInWearStats() { return status.equals("Possédée") || status.equals("Au coffre/prêtée") || status.equals("Prêt/test") || status.equals("Prêt-test"); }
    double priceEuros() { return parseNumber(purchasePrice); }

    static double parseNumber(String s) {
        if (s == null) return -1;
        String clean = s.trim().replace("€", "").replace(" ", "").replace(",", ".");
        if (clean.isEmpty()) return -1;
        try { return Double.parseDouble(clean); } catch (NumberFormatException e) { return -1; }
    }

    JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id); o.put("brand", brand); o.put("model", model);
        o.put("reference", reference); o.put("yearEdition", yearEdition); o.put("status", status);
        o.put("movementType", movementType); o.put("calibre", calibre);
        o.put("powerReserve", powerReserve);
        o.put("watchType", watchType); o.put("nationality", nationality);
        o.put("boxId", boxId);
        o.put("diameter", diameter); o.put("lugToLug", lugToLug);
        o.put("thickness", thickness); o.put("lugWidth", lugWidth); o.put("waterResistance", waterResistance);
        o.put("purchaseDate", purchaseDate); o.put("purchasePrice", purchasePrice);
        o.put("seller", seller); o.put("saleDate", saleDate); o.put("salePrice", salePrice); o.put("buyer", buyer); o.put("serial", serial); o.put("notes", notes);
        o.put("returnDate", returnDate); o.put("warrantyEnd", warrantyEnd);
        o.put("serviceDate", serviceDate);
        o.put("photoUri", photoUri); o.put("cropScale", cropScale); o.put("cropX", cropX); o.put("cropY", cropY); o.put("docUri", docUri); o.put("docName", docName);
        JSONArray tg = new JSONArray(); for (String t : tags) tg.put(t); o.put("tags", tg);
        JSONArray wt = new JSONArray(); for (String t : watchTypes) wt.put(t); o.put("watchTypes", wt);
        JSONArray na = new JSONArray(); for (String t : nationalities) na.put(t); o.put("nationalities", na);
        return o;
    }

    static Watch fromJson(JSONObject o) {
        Watch w = new Watch();
        w.id = o.optString("id", w.id);
        w.brand = o.optString("brand"); w.model = o.optString("model");
        w.reference = o.optString("reference"); w.yearEdition = o.optString("yearEdition");
        w.status = o.optString("status", "Possédée"); if (w.status.equals("Vendue")) w.status="Vendue/perdue"; if (w.status.equals("Prêt-test")) w.status="Prêt/test";
        w.movementType = o.optString("movementType", "À définir");
        w.calibre = o.optString("calibre");
        w.powerReserve = o.optString("powerReserve");
        w.watchType = o.optString("watchType");
        w.nationality = o.optString("nationality");
        w.boxId = o.optString("boxId");
        w.diameter = o.optString("diameter"); w.lugToLug = o.optString("lugToLug");
        w.thickness = o.optString("thickness"); w.lugWidth = o.optString("lugWidth"); w.waterResistance = o.optString("waterResistance");
        w.purchaseDate = o.optString("purchaseDate");
        w.purchasePrice = o.optString("purchasePrice");
        w.seller = o.optString("seller"); w.saleDate=o.optString("saleDate"); w.salePrice=o.optString("salePrice"); w.buyer=o.optString("buyer"); w.serial = o.optString("serial");
        w.returnDate = o.optString("returnDate");
        w.warrantyEnd = o.optString("warrantyEnd");
        w.serviceDate = o.optString("serviceDate");
        w.notes = o.optString("notes");
        w.photoUri = o.optString("photoUri"); w.cropScale = (float) o.optDouble("cropScale", 1); w.cropX = (float) o.optDouble("cropX", 0); w.cropY = (float) o.optDouble("cropY", 0);
        w.docUri = o.optString("docUri"); w.docName = o.optString("docName");
        JSONArray tg = o.optJSONArray("tags");
        if (tg != null) for (int i = 0; i < tg.length(); i++) {
            String t = Store.normalizeTag(tg.optString(i));
            if (!t.isEmpty() && !w.tags.contains(t)) w.tags.add(t);
        }
        JSONArray wt = o.optJSONArray("watchTypes");
        if (wt != null) for (int i = 0; i < wt.length(); i++) {
            String t = wt.optString(i).trim();
            if (!t.isEmpty() && !w.watchTypes.contains(t)) w.watchTypes.add(t);
        }
        if (w.watchTypes.isEmpty() && !w.watchType.isEmpty()) w.watchTypes.add(w.watchType);
        JSONArray na = o.optJSONArray("nationalities");
        if (na != null) for (int i = 0; i < na.length(); i++) {
            String t = na.optString(i).trim();
            if (!t.isEmpty() && !w.nationalities.contains(t)) w.nationalities.add(t);
        }
        if (w.nationalities.isEmpty() && !w.nationality.isEmpty()) {
            for (String t : w.nationality.split("[;,]")) {
                String clean = t.trim();
                if (!clean.isEmpty() && !w.nationalities.contains(clean)) w.nationalities.add(clean);
            }
        }
        return w;
    }
}

/** Une montre portée un jour donné, avec sa photo du jour éventuelle. */
final class WearEntry {
    String watchId = "";
    String photoUri = "";   // photo du jour référencée, jamais copiée
    float cropScale = 1f; float cropX = 0f; float cropY = 0f;
    int share = 0;          // proportion de la journée en % (pas de 5), 0 = parts égales
    final List<String> tags = new ArrayList<>(); // tags du jour, repris de la montre puis ajustables
    WearEntry() { }
    WearEntry(String watchId) { this.watchId = watchId; }
}

/** Un jour du journal de porté : une ou plusieurs montres (sans limite). */
final class WearDay {
    final List<WearEntry> entries = new ArrayList<>();
    String note = "";

    WearEntry first() { return entries.isEmpty() ? null : entries.get(0); }
    boolean has(String watchId) {
        for (WearEntry e : entries) if (e.watchId.equals(watchId)) return true;
        return false;
    }
    /** Fraction de journée de cette entrée : proportion si renseignée, sinon parts égales. */
    double shareOf(WearEntry e) {
        boolean any = false;
        for (WearEntry x : entries) if (x.share > 0) any = true;
        if (!any) return entries.isEmpty() ? 0 : 1.0 / entries.size();
        return e.share / 100.0;
    }
    WearEntry entry(String watchId) {
        for (WearEntry e : entries) if (e.watchId.equals(watchId)) return e;
        return null;
    }
}

/** Une boîte virtuelle de la collection. */
final class WatchBox {
    String id = UUID.randomUUID().toString();
    String name = "";
    WatchBox() { }
    WatchBox(String name) { this.name = name; }
}

/** Appartenance datée : à partir de fromDate, la montre est dans boxId ("" = sans boîte).
 *  Les stats par boîte attribuent chaque porté à la boîte du jour porté. */
final class BoxMove {
    String watchId = "";
    String boxId = "";
    String fromDate = "";   // ISO
    BoxMove() { }
    BoxMove(String watchId, String boxId, String fromDate) {
        this.watchId = watchId; this.boxId = boxId; this.fromDate = fromDate;
    }
}

/** Tag de la banque : nom sans #, jour de rappel éventuel (1 lundi … 7 dimanche, 0 aucun). */
final class TagDef {
    String name = "";
    int weekday = 0;
    int moment = 1; // 1 matin, 2 soir
    TagDef() { }
    TagDef(String name) { this.name = name; }
}

/** Point de précision : heure affichée par la montre et heure réelle du tap. */
final class AccuracyPoint {
    String watchId = "";
    String seriesId = "";
    long realMillis = 0;   // heure réelle du téléphone au tap
    long watchMillis = 0;  // heure affichée par la montre, interprétée en heure locale
    String note = "";
}

final class ReserveTest {
    String watchId = "";
    long startMillis = 0;
    long stopMillis = 0; // 0 = en cours
}

final class Store {
    private static final String PREFS = "watchdrawer";
    private static final String KEY = "data_v1";

    final List<Watch> watches = new ArrayList<>();
    final List<WatchBox> boxes = new ArrayList<>();
    final List<BoxMove> boxMoves = new ArrayList<>();
    final List<TagDef> tagBank = new ArrayList<>();
    final List<AccuracyPoint> accuracyPoints = new ArrayList<>();
    final List<ReserveTest> reserveTests = new ArrayList<>();
    /** Participation aux rappels de tag : "2026-12-29|TitaniumTuesday" -> 1 participé, -1 décliné. */
    final Map<String, Integer> tagParticipation = new LinkedHashMap<>();
    final Map<String, String> accuracySeries = new LinkedHashMap<>(); // watchId -> série courante
    /** date ISO (2026-12-22) -> porté du jour */
    final Map<String, WearDay> wear = new LinkedHashMap<>();

    private final SharedPreferences prefs;
    /** Vrai si le JSON local était illisible : copie de secours conservée. */
    boolean recoveredCorrupt = false;

    Store(Context ctx) {
        prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY, null);
        if (raw == null) {
            seedExamples();
            save();
        } else {
            try { loadFromJson(new JSONObject(raw)); }
            catch (JSONException e) {
                // Jamais d'écrasement silencieux : le JSON illisible est gardé
                // sous une clé de secours avant toute sauvegarde suivante.
                recoveredCorrupt = true;
                try {
                    prefs.edit().putString(KEY + "_corrupt_backup", raw)
                            .putLong(KEY + "_corrupt_at", System.currentTimeMillis())
                            .apply();
                } catch (Exception ignored) { }
            }
        }
    }

    /** Exemples de départ : les montres de Vincent, noms et statut seulement.
     *  Aucune spec ni prix inventés, tout est modifiable et supprimable. */
    private void seedExamples() {
        addSeed("Christopher Ward", "Sealander GMT", "Possédée", "", "", "");
        addSeed("Farer", "Resolute", "Possédée", "", "", "");
        addSeed("Citizen", "PMD56 Titane", "Possédée", "", "", "");
        addSeed("Formex", "Reef 39.5", "Prêt-test", "39,5", "45,5", "22");
        addSeed("Yema", "Vintage champagne", "Possédée", "", "", "");
        addSeed("Seiko", "SNKL43", "Possédée", "", "", "");
    }

    private void addSeed(String brand, String model, String status,
                         String diameter, String lugToLug, String lugWidth) {
        Watch w = new Watch();
        w.brand = brand; w.model = model; w.status = status;
        w.diameter = diameter; w.lugToLug = lugToLug; w.lugWidth = lugWidth;
        watches.add(w);
    }

    Watch byId(String id) {
        if (id == null) return null;
        for (Watch w : watches) if (w.id.equals(id)) return w;
        return null;
    }

    WatchBox boxById(String id) {
        if (id == null || id.isEmpty()) return null;
        for (WatchBox b : boxes) if (b.id.equals(id)) return b;
        return null;
    }

    String boxName(String id) {
        WatchBox b = boxById(id);
        return b != null ? b.name : "";
    }

    static String normalizeTag(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        while (t.startsWith("#")) t = t.substring(1).trim();
        return t.replaceAll("\\s+", "");
    }

    TagDef tagDef(String name) {
        String n = normalizeTag(name);
        for (TagDef t : tagBank) if (t.name.equalsIgnoreCase(n)) return t;
        return null;
    }

    /** Ajoute à la banque si absent, renvoie le nom canonique. */
    String ensureTag(String raw) {
        String n = normalizeTag(raw);
        if (n.isEmpty()) return "";
        TagDef existing = tagDef(n);
        if (existing != null) return existing.name;
        tagBank.add(new TagDef(n));
        return n;
    }

    List<Watch> watchesInBox(String boxId) {
        List<Watch> out = new ArrayList<>();
        for (Watch w : watches) if (w.boxId.equals(boxId == null ? "" : boxId)) out.add(w);
        return out;
    }

    /** Déplace une montre (une seule boîte à la fois), historique daté à aujourd’hui. */
    void moveWatch(Watch w, String newBoxId) {
        String target = newBoxId == null ? "" : newBoxId;
        if (w.boxId.equals(target)) return;
        w.boxId = target;
        String today = LocalDate.now().toString();
        boxMoves.removeIf(m -> m.watchId.equals(w.id) && m.fromDate.equals(today));
        boxMoves.add(new BoxMove(w.id, target, today));
    }

    /** Boîte de la montre à une date donnée, d’après l’historique daté. */
    String boxIdOn(String watchId, LocalDate date) {
        String best = null;
        LocalDate bestDate = null;
        boolean hasMoves = false;
        for (BoxMove m : boxMoves) {
            if (!m.watchId.equals(watchId)) continue;
            hasMoves = true;
            try {
                LocalDate d = LocalDate.parse(m.fromDate);
                if (!d.isAfter(date) && (bestDate == null || !d.isBefore(bestDate))) {
                    bestDate = d; best = m.boxId;
                }
            } catch (Exception ignored) { }
        }
        if (best != null) return best;
        if (hasMoves) return "";   // avant le premier rangement : sans boîte
        Watch w = byId(watchId);
        return w != null ? w.boxId : "";
    }

    void removeBox(String id) {
        for (Watch w : watchesInBox(id)) moveWatch(w, "");
        boxes.removeIf(b -> b.id.equals(id));
    }

    String currentSeries(String watchId) {
        String id = accuracySeries.get(watchId);
        if (id == null || id.isEmpty()) {
            id = UUID.randomUUID().toString();
            accuracySeries.put(watchId, id);
        }
        return id;
    }

    void newAccuracySeries(String watchId) {
        accuracySeries.put(watchId, UUID.randomUUID().toString());
    }

    List<AccuracyPoint> pointsFor(String watchId, String seriesId) {
        List<AccuracyPoint> out = new ArrayList<>();
        for (AccuracyPoint pt : accuracyPoints) {
            if (pt.watchId.equals(watchId)
                    && (seriesId == null || pt.seriesId.equals(seriesId))) out.add(pt);
        }
        out.sort((a, b) -> Long.compare(a.realMillis, b.realMillis));
        return out;
    }

    void removeWatch(String id) {
        watches.removeIf(w -> w.id.equals(id));
        accuracyPoints.removeIf(pt -> pt.watchId.equals(id));
        accuracySeries.remove(id);
        boxMoves.removeIf(m -> m.watchId.equals(id));
        for (WearDay d : wear.values()) d.entries.removeIf(e -> e.watchId.equals(id));
        wear.values().removeIf(d -> d.entries.isEmpty());
    }

    WearDay day(LocalDate date) { return wear.get(date.toString()); }

    /** Ajoute une montre au jour (sans écraser les autres, sans doublon). */
    void addToDay(LocalDate date, String watchId) {
        WearDay d = wear.get(date.toString());
        if (d == null) { d = new WearDay(); wear.put(date.toString(), d); }
        if (!d.has(watchId)) {
            WearEntry e = new WearEntry(watchId);
            Watch w = byId(watchId);
            if (w != null) e.tags.addAll(w.tags);
            applyParticipation(date, e);
            d.entries.add(e);
            equalizeShares(d);
        }
    }

    /** Parts égales arrondies au pas de 5 %, total 100 %. */
    static void equalizeShares(WearDay d) {
        int n = d.entries.size();
        if (n == 0) return;
        if (n == 1) { d.entries.get(0).share = 100; return; }
        int base = (100 / n / 5) * 5;
        int rest = 100 - base * n;
        for (int i = 0; i < n; i++) {
            d.entries.get(i).share = base + (rest >= 5 ? 5 : 0);
            if (rest >= 5) rest -= 5;
        }
    }

    int participation(LocalDate date, String tag) {
        Integer v = tagParticipation.get(date + "|" + ensureTagName(tag));
        return v == null ? 0 : v;
    }

    private String ensureTagName(String tag) {
        TagDef t = tagDef(tag);
        return t != null ? t.name : normalizeTag(tag);
    }

    /** Marque participé (1), décliné (-1) ou efface (0) pour date+tag.
     *  Participé ajoute le tag aux entrées du jour, décliné le retire. */
    void setParticipation(LocalDate date, String tag, int state) {
        String name = ensureTag(tag);
        if (name.isEmpty()) return;
        String key = date + "|" + name;
        if (state == 0) tagParticipation.remove(key);
        else tagParticipation.put(key, state > 0 ? 1 : -1);
        WearDay d = wear.get(date.toString());
        if (d != null && state != 0) {
            for (WearEntry e : d.entries) {
                if (state > 0) { if (!e.tags.contains(name)) e.tags.add(name); }
                else e.tags.remove(name);
            }
        }
    }

    /** Symboles ✔/✖ du jour, un par tag à rappel marqué, ordre alphabétique. */
    String participationMarks(LocalDate date) {
        List<String> keys = new ArrayList<>();
        for (String k : tagParticipation.keySet())
            if (k.startsWith(date + "|")) keys.add(k);
        keys.sort(String::compareTo);
        StringBuilder out = new StringBuilder();
        for (String k : keys) out.append(tagParticipation.get(k) > 0 ? "✔" : "✖");
        return out.toString();
    }

    /** Applique les états du jour à une entrée nouvellement ajoutée. */
    private void applyParticipation(LocalDate date, WearEntry e) {
        for (Map.Entry<String, Integer> en : tagParticipation.entrySet()) {
            if (!en.getKey().startsWith(date + "|")) continue;
            String name = en.getKey().substring(date.toString().length() + 1);
            if (en.getValue() > 0) { if (!e.tags.contains(name)) e.tags.add(name); }
            else e.tags.remove(name);
        }
    }

    void removeFromDay(LocalDate date, String watchId) {
        WearDay d = wear.get(date.toString());
        if (d == null) return;
        d.entries.removeIf(e -> e.watchId.equals(watchId));
        if (d.entries.isEmpty()) wear.remove(date.toString());
        else equalizeShares(d);
    }

    /** Remplace la sélection du jour, photos conservées, proportions en % par montre. */
    void setDaySelection(LocalDate date, List<String> watchIds,
                         java.util.Map<String, Integer> shares) {
        if (watchIds.isEmpty()) { wear.remove(date.toString()); return; }
        WearDay old = wear.get(date.toString());
        WearDay d = new WearDay();
        if (old != null) d.note = old.note;
        for (String id : watchIds) {
            WearEntry e = old != null ? old.entry(id) : null;
            if (e == null) {
                e = new WearEntry(id);
                Watch w = byId(id);
                if (w != null) e.tags.addAll(w.tags);
            }
            e.share = shares != null ? shares.getOrDefault(id, 0) : 0;
            applyParticipation(date, e);
            d.entries.add(e);
        }
        if (d.entries.size() == 1) d.entries.get(0).share = 100;
        wear.put(date.toString(), d);
    }

    /** Jours portés pondérés par la proportion de chaque journée. */
    double wearDays(String watchId) {
        double n = 0;
        for (WearDay d : wear.values()) {
            WearEntry e = d.entry(watchId);
            if (e != null) n += d.shareOf(e);
        }
        return n;
    }

    double wearDaysBetween(String watchId, LocalDate from, LocalDate to) {
        double n = 0;
        for (Map.Entry<String, WearDay> e : wear.entrySet()) {
            WearEntry en = e.getValue().entry(watchId);
            if (en == null) continue;
            try {
                LocalDate d = LocalDate.parse(e.getKey());
                if (!d.isBefore(from) && !d.isAfter(to)) n += e.getValue().shareOf(en);
            } catch (Exception ignored) { }
        }
        return n;
    }

    LocalDate lastWorn(String watchId) {
        LocalDate best = null;
        for (Map.Entry<String, WearDay> e : wear.entrySet()) {
            if (!e.getValue().has(watchId)) continue;
            try {
                LocalDate d = LocalDate.parse(e.getKey());
                if (best == null || d.isAfter(best)) best = d;
            } catch (Exception ignored) { }
        }
        return best;
    }

    JSONObject toJson() throws JSONException {
        JSONObject root = new JSONObject();
        root.put("app", "Watch Drawer");
        root.put("version", 8);
        JSONArray arr = new JSONArray();
        for (Watch w : watches) arr.put(w.toJson());
        root.put("watches", arr);
        JSONObject wearObj = new JSONObject();
        for (Map.Entry<String, WearDay> e : wear.entrySet()) {
            JSONObject d = new JSONObject();
            JSONArray entries = new JSONArray();
            for (WearEntry en : e.getValue().entries) {
                JSONObject eo = new JSONObject();
                eo.put("watchId", en.watchId);
                eo.put("photoUri", en.photoUri); eo.put("cropScale", en.cropScale); eo.put("cropX", en.cropX); eo.put("cropY", en.cropY);
                eo.put("share", en.share);
                JSONArray etg = new JSONArray(); for (String t : en.tags) etg.put(t);
                eo.put("tags", etg);
                entries.put(eo);
            }
            d.put("entries", entries);
            WearEntry first = e.getValue().first();
            d.put("watchId", first != null ? first.watchId : "");
            d.put("photoUri", first != null ? first.photoUri : "");
            d.put("note", e.getValue().note);
            wearObj.put(e.getKey(), d);
        }
        root.put("wear", wearObj);
        JSONArray boxArr = new JSONArray();
        for (WatchBox b : boxes) {
            JSONObject bo = new JSONObject();
            bo.put("id", b.id); bo.put("name", b.name);
            boxArr.put(bo);
        }
        root.put("boxes", boxArr);
        JSONArray moveArr = new JSONArray();
        for (BoxMove m : boxMoves) {
            JSONObject mo = new JSONObject();
            mo.put("watchId", m.watchId); mo.put("boxId", m.boxId);
            mo.put("fromDate", m.fromDate);
            moveArr.put(mo);
        }
        root.put("boxMoves", moveArr);
        JSONArray tagArr = new JSONArray();
        for (TagDef t : tagBank) {
            JSONObject to = new JSONObject();
            to.put("name", t.name); to.put("weekday", t.weekday); to.put("moment", t.moment);
            tagArr.put(to);
        }
        root.put("tagBank", tagArr);
        JSONArray accArr = new JSONArray();
        for (AccuracyPoint pt : accuracyPoints) {
            JSONObject ao = new JSONObject();
            ao.put("watchId", pt.watchId); ao.put("seriesId", pt.seriesId);
            ao.put("realMillis", pt.realMillis); ao.put("watchMillis", pt.watchMillis);
            ao.put("note", pt.note);
            accArr.put(ao);
        }
        root.put("accuracyPoints", accArr);
        JSONObject seriesObj = new JSONObject();
        for (Map.Entry<String, String> e : accuracySeries.entrySet()) {
            seriesObj.put(e.getKey(), e.getValue());
        }
        root.put("accuracySeries", seriesObj);
        JSONArray resArr = new JSONArray();
        for (ReserveTest t : reserveTests) {
            JSONObject ro = new JSONObject();
            ro.put("watchId", t.watchId); ro.put("startMillis", t.startMillis);
            ro.put("stopMillis", t.stopMillis);
            resArr.put(ro);
        }
        root.put("reserveTests", resArr);
        JSONObject partObj = new JSONObject();
        for (Map.Entry<String, Integer> e : tagParticipation.entrySet()) {
            partObj.put(e.getKey(), e.getValue());
        }
        root.put("tagParticipation", partObj);
        return root;
    }

    void loadFromJson(JSONObject root) throws JSONException {
        watches.clear();
        wear.clear();
        boxes.clear();
        boxMoves.clear();
        tagBank.clear();
        accuracyPoints.clear();
        accuracySeries.clear();
        reserveTests.clear();
        tagParticipation.clear();
        JSONArray boxArr = root.optJSONArray("boxes");
        if (boxArr != null) {
            for (int i = 0; i < boxArr.length(); i++) {
                JSONObject o = boxArr.optJSONObject(i);
                if (o == null) continue;
                WatchBox b = new WatchBox(o.optString("name"));
                b.id = o.optString("id", b.id);
                boxes.add(b);
            }
        }
        JSONArray moveArr = root.optJSONArray("boxMoves");
        if (moveArr != null) {
            for (int i = 0; i < moveArr.length(); i++) {
                JSONObject o = moveArr.optJSONObject(i);
                if (o == null) continue;
                boxMoves.add(new BoxMove(o.optString("watchId"),
                        o.optString("boxId"), o.optString("fromDate")));
            }
        }
        JSONArray tagArr = root.optJSONArray("tagBank");
        if (tagArr != null) {
            for (int i = 0; i < tagArr.length(); i++) {
                JSONObject o = tagArr.optJSONObject(i);
                if (o == null) continue;
                String n = normalizeTag(o.optString("name"));
                if (!n.isEmpty() && tagDef(n) == null) {
                    TagDef t = new TagDef(n);
                    t.weekday = Math.max(0, Math.min(7, o.optInt("weekday", 0))); t.moment = o.optInt("moment", 1) == 2 ? 2 : 1;
                    tagBank.add(t);
                }
            }
        }
        JSONArray arr = root.optJSONArray("watches");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) watches.add(Watch.fromJson(o));
            }
        }
        for (Watch w : watches) for (String t : w.tags) ensureTag(t);
        JSONArray accArr = root.optJSONArray("accuracyPoints");
        if (accArr != null) {
            for (int i = 0; i < accArr.length(); i++) {
                JSONObject o = accArr.optJSONObject(i);
                if (o == null) continue;
                AccuracyPoint pt = new AccuracyPoint();
                pt.watchId = o.optString("watchId");
                pt.seriesId = o.optString("seriesId");
                pt.realMillis = o.optLong("realMillis");
                pt.watchMillis = o.optLong("watchMillis");
                pt.note = o.optString("note");
                if (!pt.watchId.isEmpty() && pt.realMillis > 0) accuracyPoints.add(pt);
            }
        }
        JSONObject seriesObj = root.optJSONObject("accuracySeries");
        if (seriesObj != null) {
            JSONArray keys = seriesObj.names();
            if (keys != null) for (int i = 0; i < keys.length(); i++) {
                String k = keys.optString(i);
                accuracySeries.put(k, seriesObj.optString(k));
            }
        }
        JSONArray resArr = root.optJSONArray("reserveTests");
        if (resArr != null) {
            for (int i = 0; i < resArr.length(); i++) {
                JSONObject o = resArr.optJSONObject(i);
                if (o == null) continue;
                ReserveTest t = new ReserveTest();
                t.watchId = o.optString("watchId");
                t.startMillis = o.optLong("startMillis");
                t.stopMillis = o.optLong("stopMillis");
                if (!t.watchId.isEmpty() && t.startMillis > 0) reserveTests.add(t);
            }
        }
        JSONObject wearObj = root.optJSONObject("wear");
        if (wearObj != null) {
            JSONArray keys = wearObj.names();
            if (keys != null) {
                for (int i = 0; i < keys.length(); i++) {
                    String date = keys.optString(i);
                    JSONObject o = wearObj.optJSONObject(date);
                    if (o == null) continue;
                    WearDay d = new WearDay();
                    d.note = o.optString("note");
                    JSONArray entries = o.optJSONArray("entries");
                    if (entries != null) {
                        for (int j = 0; j < entries.length(); j++) {
                            JSONObject eo = entries.optJSONObject(j);
                            if (eo == null) continue;
                            WearEntry en = new WearEntry(eo.optString("watchId"));
                            en.photoUri = eo.optString("photoUri"); en.cropScale = (float) eo.optDouble("cropScale", 1); en.cropX = (float) eo.optDouble("cropX", 0); en.cropY = (float) eo.optDouble("cropY", 0);
                            en.share = eo.optInt("share", 0);
                            JSONArray etg = eo.optJSONArray("tags");
                            if (etg != null) {
                                for (int k = 0; k < etg.length(); k++) {
                                    String t = ensureTag(etg.optString(k));
                                    if (!t.isEmpty() && !en.tags.contains(t)) en.tags.add(t);
                                }
                            } else {
                                Watch w = byId(en.watchId);
                                if (w != null) en.tags.addAll(w.tags);
                            }
                            if (!en.watchId.isEmpty() && !d.has(en.watchId)) d.entries.add(en);
                        }
                    } else if (!o.optString("watchId").isEmpty()) {
                        WearEntry en = new WearEntry(o.optString("watchId"));
                        en.photoUri = o.optString("photoUri");
                        d.entries.add(en);
                    }
                    if (!d.entries.isEmpty()) wear.put(date, d);
                }
            }
        }
        JSONObject partObj = root.optJSONObject("tagParticipation");
        if (partObj != null) {
            JSONArray pkeys = partObj.names();
            if (pkeys != null) for (int i = 0; i < pkeys.length(); i++) {
                String k = pkeys.optString(i);
                int v = partObj.optInt(k, 0);
                int sep = k.indexOf('|');
                if (sep > 0 && v != 0) {
                    String name = ensureTag(k.substring(sep + 1));
                    if (!name.isEmpty())
                        tagParticipation.put(k.substring(0, sep) + "|" + name, v > 0 ? 1 : -1);
                }
            }
        }
    }

    void save() {
        try { prefs.edit().putString(KEY, toJson().toString()).apply(); }
        catch (JSONException ignored) { }
    }
}
