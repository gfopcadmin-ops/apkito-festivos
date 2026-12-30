package com.apkito.festivos;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkito.uikit.Ui;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Días festivos 2026 y 2027 — festivos nacionales de México (LFT art. 74) y de España
 * (calendario laboral estatal), con día de la semana y cuenta atrás.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF5B4BE8, C2 = 0xFF9F8CF7;
    private static final int DARK = 0xFF1B1648, LIME = 0xFFC7F464, SOFT = 0xFFC9C5F5;

    private Ui ui;
    private final TextView[] paisChips = new TextView[2];
    private final TextView[] anioChips = new TextView[2];
    private int pais = 0, anio = 0; // pais: 0 MX, 1 ES; anio: 0 -> 2026, 1 -> 2027
    private LinearLayout out;
    private TextView nextBox;

    // {mes, dia, "nombre"}
    private static final String[][] MX26 = {{"1", "1", "Año Nuevo"}, {"2", "2", "Día de la Constitución"}, {"3", "16", "Natalicio de Benito Juárez"}, {"5", "1", "Día del Trabajo"}, {"9", "16", "Día de la Independencia"}, {"11", "16", "Día de la Revolución"}, {"12", "25", "Navidad"}};
    private static final String[][] MX27 = {{"1", "1", "Año Nuevo"}, {"2", "1", "Día de la Constitución"}, {"3", "15", "Natalicio de Benito Juárez"}, {"5", "1", "Día del Trabajo"}, {"9", "16", "Día de la Independencia"}, {"11", "15", "Día de la Revolución"}, {"12", "25", "Navidad"}};
    private static final String[][] ES26 = {{"1", "1", "Año Nuevo"}, {"1", "6", "Epifanía del Señor"}, {"4", "3", "Viernes Santo"}, {"5", "1", "Fiesta del Trabajo"}, {"8", "15", "Asunción de la Virgen"}, {"10", "12", "Fiesta Nacional de España"}, {"11", "1", "Todos los Santos"}, {"12", "6", "Día de la Constitución Española"}, {"12", "8", "Inmaculada Concepción"}, {"12", "25", "Navidad"}};
    private static final String[][] ES27 = {{"1", "1", "Año Nuevo"}, {"1", "6", "Epifanía del Señor"}, {"3", "26", "Viernes Santo"}, {"5", "1", "Fiesta del Trabajo"}, {"8", "15", "Asunción de la Virgen"}, {"10", "12", "Fiesta Nacional de España"}, {"11", "1", "Todos los Santos"}, {"12", "6", "Día de la Constitución Española"}, {"12", "8", "Inmaculada Concepción"}, {"12", "25", "Navidad"}};

    private static final String[] DIAS = {"domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado"};
    private static final String[] MESES = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APKito · Calendario", "Días festivos 2026 y 2027",
                "Festivos nacionales de México y España, con día de la semana, cuántos días faltan y las reglas de cada país.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout sel = ui.card();
        sel.addView(ui.tv("País", 13, ui.muted, false));
        LinearLayout pr = ui.row();
        String[] ps = {"México", "España"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(ps[i], i == 0, C1);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { pais = idx; paint(); render(); } });
            paisChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            pr.addView(c, lp);
        }
        sel.addView(pr);
        sel.addView(ui.tv("Año", 13, ui.muted, false), ui.match(12));
        LinearLayout ar = ui.row();
        String[] as = {"2026", "2027"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(as[i], i == 0, C2);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { anio = idx; paint(); render(); } });
            anioChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            ar.addView(c, lp);
        }
        sel.addView(ar);
        body.addView(sel);

        nextBox = ui.tv("", 14, ui.ink, true);
        nextBox.setBackground(ui.rdStroke(0xFFEFFBC9, 18, 0xFFD3EF8A, 1.2f));
        nextBox.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(14));
        nextBox.setLayoutParams(ui.match(14));
        body.addView(nextBox);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Reglas que debes conocer", 16, ui.ink, true));
        rules.addView(ui.tv("México", 13.5f, C1, true), ui.match(10));
        rules.addView(ui.tv("Son 7 días de descanso obligatorio (art. 74 de la Ley Federal del Trabajo): 1 de enero, primer lunes de febrero, tercer lunes de marzo, 1 de mayo, 16 de septiembre, tercer lunes de noviembre y 25 de diciembre. Además, cada 6 años se descansa el 1 de diciembre por el cambio de administración federal (ello ocurrirá en 2030). Los festivos de los lunes se mueven para crear fines de semana largos.", 12.5f, ui.muted, false), ui.match(4));
        rules.addView(ui.tv("España", 13.5f, C1, true), ui.match(12));
        rules.addView(ui.tv("El calendario laboral estatal fija 10 festivos nacionales: 1 y 6 de enero, Viernes Santo, 1 de mayo, 15 de agosto, 12 de octubre, 1 de noviembre, 6 y 8 de diciembre y 25 de diciembre. Cada comunidad autónoma y municipio añade hasta 2 locales, y los festivos que caen en domingo pueden trasladarse según la comunidad (no es automático). El Viernes Santo depende de la Pascua: 3 de abril en 2026 y 26 de marzo en 2027.", 12.5f, ui.muted, false), ui.match(4));
        body.addView(rules);

        TextView foot = ui.tv("Hecho por APKito · datos oficiales de cada país, revisa siempre tu convenio o comunidad autónoma.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paint();
        render();
    }

    private void paint() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == pais;
            paisChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            paisChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            paisChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
            boolean on2 = i == anio;
            anioChips[i].setTextColor(on2 ? 0xFFFFFFFF : ui.ink);
            anioChips[i].setBackground(on2 ? ui.rd(C2, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            anioChips[i].setTypeface(on2 ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    private String[][] data() {
        if (pais == 0) return anio == 0 ? MX26 : MX27;
        return anio == 0 ? ES26 : ES27;
    }

    private static Calendar cal(int y, int m, int d) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.clear();
        c.set(y, m - 1, d);
        return c;
    }

    private static long todayUtc() {
        Calendar now = Calendar.getInstance();
        Calendar u = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        u.clear();
        u.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        return u.getTimeInMillis();
    }

    private void render() {
        out.removeAllViews();
        int y = anio == 0 ? 2026 : 2027;
        String[][] list = data();
        long today = todayUtc();

        // Próximo festivo entre todas las listas (MX/ES 2026-2027)
        List<String[]> all = new ArrayList<>();
        String[][] idx = {{"México", "1"}, {"España", "1"}};
        for (String[] e : list) all.add(e);
        String nextName = null; long nextMs = Long.MAX_VALUE; int nextM = 0, nextD = 0, nextY = 0;
        for (String[] e : all) {
            Calendar c = cal(y, Integer.parseInt(e[0]), Integer.parseInt(e[1]));
            long ms = c.getTimeInMillis();
            if (ms >= today && ms < nextMs) { nextMs = ms; nextName = e[2]; nextM = Integer.parseInt(e[0]); nextD = Integer.parseInt(e[1]); nextY = y; }
        }
        // también mira el otro año por si el actual ya pasó
        for (int yy = 2026; yy <= 2027; yy++) {
            for (String[] e : (pais == 0 ? (yy == 2026 ? MX26 : MX27) : (yy == 2026 ? ES26 : ES27))) {
                Calendar c = cal(yy, Integer.parseInt(e[0]), Integer.parseInt(e[1]));
                long ms = c.getTimeInMillis();
                if (ms >= today && ms < nextMs) { nextMs = ms; nextName = e[2]; nextM = Integer.parseInt(e[0]); nextD = Integer.parseInt(e[1]); nextY = yy; }
            }
        }
        if (nextName != null) {
            long days = (nextMs - today) / 86400000L;
            Calendar c = cal(nextY, nextM, nextD);
            String fecha = DIAS[c.get(Calendar.DAY_OF_WEEK) - 1] + " " + nextD + " de " + MESES[nextM - 1] + " de " + nextY;
            String cd = days == 0 ? "¡es hoy!" : (days == 1 ? "¡es mañana!" : "faltan " + days + " días");
            nextBox.setText("Próximo festivo (" + (pais == 0 ? "México" : "España") + "): " + nextName + "\n" + fecha + " · " + cd);
        } else {
            nextBox.setText("No hay más festivos en las fechas cargadas.");
        }

        LinearLayout card = ui.card();
        card.addView(ui.tv((pais == 0 ? "México" : "España") + " · " + y + " · " + list.length + " festivos nacionales", 15.5f, ui.ink, true));
        for (String[] e : list) {
            int m = Integer.parseInt(e[0]), d = Integer.parseInt(e[1]);
            Calendar c = cal(y, m, d);
            long ms = c.getTimeInMillis();
            boolean past = ms < today;
            boolean isNext = ms == nextMs;

            LinearLayout row = ui.row();
            row.setPadding(0, ui.dp(10), 0, ui.dp(10));

            LinearLayout badge = ui.col();
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(ui.rd(isNext ? 0xFFC7F464 : (pais == 0 ? 0xFFE9E5FF : 0xFFE3F2FF), 14));
            TextView dn = ui.tv(String.valueOf(d), 19, isNext ? DARK : ui.ink, true);
            dn.setGravity(Gravity.CENTER);
            TextView mn = ui.tv(MESES[m - 1].substring(0, 3).toUpperCase(Locale.ROOT), 10.5f, isNext ? DARK : ui.muted, true);
            mn.setGravity(Gravity.CENTER);
            badge.addView(dn);
            badge.addView(mn);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ui.dp(52), ui.dp(52));
            blp.rightMargin = ui.dp(12);
            row.addView(badge, blp);

            LinearLayout col = ui.col();
            col.addView(ui.tv(e[2] + (isNext ? "  ·  próximo" : ""), 15, past ? ui.muted : ui.ink, true));
            col.addView(ui.tv(DIAS[c.get(Calendar.DAY_OF_WEEK) - 1] + " " + d + " de " + MESES[m - 1], 13, ui.muted, false));
            row.addView(col, ui.weight(1f));
            card.addView(row);
            if (e != list[list.length - 1]) {
                View line = new View(this);
                line.setBackgroundColor(ui.line);
                card.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(1)));
            }
        }
        card.addView(ui.tv(pais == 0
                ? "Los lunes festivos ya están aplicados (primer lunes de febrero, tercer lunes de marzo y de noviembre)."
                : "Festivos estatales; tu comunidad autónoma puede añadir hasta 2 días más y trasladar los que caen en domingo.", 12, ui.muted, false), ui.match(10));
        out.addView(card);
    }
}
