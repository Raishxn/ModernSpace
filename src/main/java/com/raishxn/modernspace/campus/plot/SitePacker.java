package com.raishxn.modernspace.campus.plot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.raishxn.modernspace.ModernSpace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Packs runtime catalog machines into the authored machine sites of a file preset (Woodland Lakes v2).
 * EN: these layouts have no packable halls: every machine gets one authored site (its "court"). Largest machine first,
 *     into the smallest free court it fits, preferring the same stage and district; the forecourt stays in front.
 * PT: esses layouts não têm galpões para encaixe: cada máquina ganha um lote autoral (o "court"). Da maior para a menor,
 *     no menor lote livre que a comporta, preferindo o mesmo estágio e distrito; o pátio de chegada fica na frente.
 * ZH: 这类布局没有可装填的厂房：每台机器占用一个预设场地（court）。从大到小放入能容纳的最小空闲场地，优先同阶段、同区域，前方保留到达广场。
 */
final class SitePacker {
    /** Blocks kept north of the machine for the forecourt and its sign. */
    static final int FORECOURT = 4;

    private SitePacker() {}

    record Site(String stage, String district, int x, int z, PlannedCampus.Bounds court, PlannedCampus.Bounds apron) {}

    /** The authored sites of a layout, or an empty list when its plots carry no court bounds. */
    static List<Site> sites(JsonObject layout) {
        List<Site> sites = new ArrayList<>();
        if (!layout.has("plots")) return sites;
        for (var element : layout.getAsJsonArray("plots")) {
            JsonObject plot = element.getAsJsonObject();
            if (!plot.has("courtBounds")) return List.of();
            JsonArray b = plot.getAsJsonArray("courtBounds");
            // EN: the paved apron drawn for the site; the court around it also holds trees. PT: o pátio pavimentado
            //     desenhado para o lote; o court em volta também tem árvores. ZH: 场地铺装区；外围 court 还有树木。
            JsonArray a = plot.has("apronBounds") ? plot.getAsJsonArray("apronBounds") : b;
            sites.add(new Site(plot.get("stage").getAsString(), plot.has("district") ? plot.get("district").getAsString() : "",
                    plot.get("x").getAsInt(), plot.get("z").getAsInt(),
                    new PlannedCampus.Bounds(b.get(0).getAsInt(), b.get(1).getAsInt(), b.get(2).getAsInt(), b.get(3).getAsInt()),
                    new PlannedCampus.Bounds(a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt(), a.get(3).getAsInt())));
        }
        return sites;
    }

    static List<PlannedCampus.Plot> pack(String preset, List<Site> sites, Collection<JsonObject> catalog, List<JsonObject> unplaced) {
        List<JsonObject> machines = new ArrayList<>();
        for (JsonObject json : catalog) {
            int copies = json.has("copies") ? json.get("copies").getAsInt() : 1;
            for (int slot = 0; slot < copies; slot++) machines.add(json);
        }
        machines.sort(Comparator.comparingInt((JsonObject m) -> area(m)).reversed().thenComparing(m -> m.get("id").getAsString()));
        List<Site> free = new ArrayList<>(sites);
        List<PlannedCampus.Plot> plots = new ArrayList<>();
        java.util.Map<String, Integer> slots = new java.util.HashMap<>();
        for (JsonObject machine : machines) {
            var size = machine.getAsJsonArray("size");
            int w = size.get(0).getAsInt(), h = size.get(1).getAsInt(), d = size.get(2).getAsInt();
            String stage = machine.get("stage").getAsString(), theme = machine.get("theme").getAsString();
            Site best = null; int bestRank = Integer.MAX_VALUE; long bestArea = Long.MAX_VALUE;
            for (Site site : free) {
                if (site.apron.width() < w || site.apron.depth() < d) continue;
                int rank = (site.stage.startsWith(stage) ? 0 : 2) + (site.district.equals(theme) ? 0 : 1);
                long courtArea = (long) site.apron.width() * site.apron.depth();
                if (rank < bestRank || rank == bestRank && courtArea < bestArea) { best = site; bestRank = rank; bestArea = courtArea; }
            }
            if (best == null) { unplaced.add(machine); continue; }
            free.remove(best);
            // Centred on the apron, so the whole footprint and the controller stay on the drawn area.
            var apron = best.apron;
            int x = apron.minX() + (apron.width() - w) / 2;
            int z = Math.max(apron.minZ(), Math.min(apron.maxZ() - d + 1, Math.max(best.court.minZ() + FORECOURT, apron.minZ() + (apron.depth() - d) / 2)));
            var anchor = machine.getAsJsonArray("groundOffset");
            String id = machine.get("id").getAsString();
            int slot = slots.merge(id, 1, Integer::sum) - 1;
            plots.add(new PlannedCampus.Plot(id, stage, x, z, w, h, d,
                    x + anchor.get(0).getAsInt(), 1 + anchor.get(1).getAsInt(), z + anchor.get(2).getAsInt(),
                    machine.get("patternResource").getAsString(), slot, theme,
                    machine.has("displayNameKey") ? machine.get("displayNameKey").getAsString() : ""));
        }
        ModernSpace.LOGGER.info("[campus:{}] Placed {} machines on {} authored sites, {} in annexes", preset, plots.size(), sites.size(), unplaced.size());
        return plots;
    }

    private static int area(JsonObject machine) {
        var size = machine.getAsJsonArray("size");
        return size.get(0).getAsInt() * size.get(2).getAsInt();
    }
}
