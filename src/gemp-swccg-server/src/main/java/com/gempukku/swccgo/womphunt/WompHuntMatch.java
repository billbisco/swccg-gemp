package com.gempukku.swccgo.womphunt;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * One Womp Hunt table. The server moves the pests; each player's poll applies their aim and any shot,
 * then advances the clock a short step so a quiet tab cannot fling a rat across the screen.
 */
public final class WompHuntMatch {
    public static final int WIDTH = 1000;
    public static final int HEIGHT = 560;
    public static final int STRIKES_TO_FIRE = 3;
    static final int BITE_RANGE = 36;
    static final int SHOT_RANGE = 120;
    static final long CLIP_MS = 1100;
    static final long TRAVEL_MS = 2200;
    static final long STEP_CAP_MS = 120;

    static final int[] SHOE = {0, 1, 1, 2, 2, 2, 3, 3, 3, 3, 4, 4, 5, 6, 7};

    public enum Site {
        BEGGARS("Tatooine: Beggar's Canyon", false, false),
        FARM("Farm", false, false),
        LARS("Tatooine: Lars' Moisture Farm", false, false),
        DUNE("Tatooine: Dune Sea", false, false),
        JAWA("Tatooine: Jawa Camp", false, false),
        TUSKEN("Tatooine: Tusken Canyon", false, false),
        STREET("Spaceport Street", true, false),
        CITY("Spaceport City", true, false),
        DOCK("Spaceport Docking Bay", true, false),
        PREFECT("Spaceport Prefect's Office", true, false),
        EISLEY("Tatooine: Mos Eisley", false, true);

        final String label;
        final boolean spaceport;
        final boolean eisley;

        Site(String label, boolean spaceport, boolean eisley) {
            this.label = label;
            this.spaceport = spaceport;
            this.eisley = eisley;
        }

        boolean mosOrPort() {
            return spaceport || eisley;
        }
    }

    static final Site[] SITES = Site.values();

    public enum Weapon {NONE, BLASTER, SABER}

    public static final class Plan {
        public final int wave;
        public final int tier;
        public final boolean boss;
        public final Site site;
        public final int pack;
        public final int superWomps;
        public final int scurriers;
        public final int superScurriers;
        public final String vipName;
        public final int vipPower;
        public final int vipAbility;
        public final Weapon vipWeapon;

        Plan(int wave, int tier, boolean boss, Site site, int pack, int superWomps, int scurriers,
             int superScurriers, String vipName, int vipPower, int vipAbility, Weapon vipWeapon) {
            this.wave = wave;
            this.tier = tier;
            this.boss = boss;
            this.site = site;
            this.pack = pack;
            this.superWomps = superWomps;
            this.scurriers = scurriers;
            this.superScurriers = superScurriers;
            this.vipName = vipName;
            this.vipPower = vipPower;
            this.vipAbility = vipAbility;
            this.vipWeapon = vipWeapon;
        }
    }

    /** Wave 1 is Beggar's Canyon. Every 12th wave is the boss. The next wave is the canyon again, harder. */
    public static Plan plan(int wave, int players) {
        int tier = (wave - 1) / 12;
        int slot = (wave - 1) % 12;
        boolean boss = slot == 11;
        Site site = boss ? Site.EISLEY : SITES[slot];
        int pack = boss ? 1 : Math.min(22, 4 + (wave - 1) + Math.max(0, players - 1) * 2);
        int superBudget = boss ? 0 : Math.min(pack / 2, Math.max(0, (wave - 2) / 3));
        int scurriers = boss ? 0 : Math.min(pack - superBudget, wave >= 4 ? Math.min(6, wave / 4) : 0);
        int womps = pack - scurriers;
        int superWomps = Math.min(womps, superBudget);
        int superScurriers = Math.min(scurriers, Math.max(0, (wave - 6) / 3));
        if (boss && tier == 0)
            return new Plan(wave, tier, true, site, 1, 0, 0, 0, "Djas Puhr", 1, 4, Weapon.NONE);
        if (boss)
            return new Plan(wave, tier, true, site, 1, 0, 0, 0, "Obi-Wan Kenobi", 5, 6, Weapon.SABER);
        return new Plan(wave, tier, false, site, pack, superWomps, scurriers, superScurriers, null, 0, 0, Weapon.NONE);
    }

    /** Printed Womp Rat ferocity, plus one labeled pip when the rat is a super. */
    public static int wompFerocity(int destiny, int otherWomps, boolean superRat) {
        return Math.max(0, destiny + otherWomps + (superRat ? 1 : 0));
    }

    /** Printed Scurrier ferocity. A super adds a labeled pip and still draws no destiny. */
    public static int scurrierFerocity(boolean mosOrPort, boolean superScurrier) {
        return (mosOrPort ? 4 : 2) + (superScurrier ? 1 : 0);
    }

    /** Eaten only when ferocity is greater than power. Ability 4 or more may add one destiny to power. */
    public static boolean eaten(int ferocity, int power, int ability, int addedDestiny) {
        int total = power + (ability >= 4 ? addedDestiny : 0);
        return ferocity > total;
    }

    /** A character's swing beats the creature only when the total is greater than defense value. */
    public static boolean fightWins(int total, int defense) {
        return total > defense;
    }

    /** Equal vertical strips. One player owns the screen. Two players split left and right. */
    public static int zoneOwner(double x, int players) {
        if (players <= 1)
            return 0;
        int zone = (int) (x / (WIDTH / (double) players));
        if (zone < 0)
            return 0;
        if (zone >= players)
            return players - 1;
        return zone;
    }

    static final class Hunter {
        final String name;
        final int seat;
        int score;
        int strikes;
        boolean fired;
        double aimX = WIDTH / 2.0;
        double aimY = HEIGHT / 2.0;
        int streak;

        Hunter(String name, int seat) {
            this.name = name;
            this.seat = seat;
        }
    }

    static final class Npc {
        final int id;
        final String name;
        final int power;
        final int ability;
        final Weapon weapon;
        final double x;
        double y;
        boolean alive = true;
        boolean running;

        Npc(int id, String name, int power, int ability, Weapon weapon, double x, double y) {
            this.id = id;
            this.name = name;
            this.power = power;
            this.ability = ability;
            this.weapon = weapon;
            this.x = x;
            this.y = y;
        }
    }

    static final class Pest {
        final int id;
        final boolean scurrier;
        final boolean boss;
        final int hitsNeeded;
        final int defense;
        final int bossPip;
        int hits;
        double x;
        double y;
        boolean alive = true;
        long lungeUntil;
        long nextLunge;
        long biteReadyAt;
        String scorer;

        Pest(int id, boolean scurrier, boolean boss, int hitsNeeded, int defense, int bossPip, double x, double y) {
            this.id = id;
            this.scurrier = scurrier;
            this.boss = boss;
            this.hitsNeeded = hitsNeeded;
            this.defense = defense;
            this.bossPip = bossPip;
            this.x = x;
            this.y = y;
        }

        boolean superPest() {
            return hitsNeeded > 1 || boss;
        }
    }

    static final class Clip {
        final long until;
        final double x;
        final double y;
        final String npc;
        final Map<String, Object> body;

        Clip(long until, double x, double y, String npc, Map<String, Object> body) {
            this.until = until;
            this.x = x;
            this.y = y;
            this.npc = npc;
            this.body = body;
        }
    }

    final String id;
    final String host;
    final int seats;
    final Random rng;
    final List<Hunter> hunters = new ArrayList<>();
    final ArrayDeque<Integer> destinyQueue = new ArrayDeque<>();
    final List<Npc> npcs = new ArrayList<>();
    final List<Pest> pests = new ArrayList<>();
    final List<Clip> clips = new ArrayList<>();

    int wave;
    int zones = 1;
    Plan current;
    boolean started;
    boolean over;
    boolean enraged;
    long lastTick;
    long travelUntil;
    int nextNpcId = 1;
    int nextPestId = 1;

    public WompHuntMatch(String id, String host, int seats, Random rng) {
        this.id = id;
        this.host = host;
        this.seats = Math.max(1, Math.min(8, seats));
        this.rng = rng == null ? new Random() : rng;
    }

    public String id() {
        return id;
    }

    public String host() {
        return host;
    }

    public int seats() {
        return seats;
    }

    public synchronized int filled() {
        return hunters.size();
    }

    public synchronized boolean started() {
        return started;
    }

    public synchronized boolean over() {
        return over;
    }

    public synchronized int join(String name) {
        if (name == null || name.isBlank())
            return -1;
        for (Hunter hunter : hunters)
            if (hunter.name.equals(name))
                return hunter.seat;
        if (hunters.size() >= seats || over)
            return -1;
        Hunter hunter = new Hunter(name, hunters.size());
        hunters.add(hunter);
        return hunter.seat;
    }

    public synchronized void queueDestiny(int... values) {
        for (int value : values)
            destinyQueue.add(value);
    }

    public synchronized void start(long now) {
        if (started || hunters.isEmpty())
            return;
        started = true;
        wave = 1;
        beginWave(now);
        lastTick = now;
    }

    /** Opens a later wave directly. Tests and only tests should call this. */
    public synchronized void jumpToWave(int wave, long now) {
        if (hunters.isEmpty())
            throw new IllegalStateException("join first");
        started = true;
        over = false;
        travelUntil = 0;
        clips.clear();
        this.wave = wave;
        beginWave(now);
        lastTick = now;
    }

    public Hunter hunter(String name) {
        for (Hunter hunter : hunters)
            if (hunter.name.equals(name))
                return hunter;
        return null;
    }

    public Npc npcNamed(String name) {
        for (Npc npc : npcs)
            if (npc.name.equals(name))
                return npc;
        return null;
    }

    public Pest pest(int index) {
        return pests.get(index);
    }

    public int livingPests() {
        int n = 0;
        for (Pest pest : pests)
            if (pest.alive)
                n++;
        return n;
    }

    public int livingNpcs() {
        int n = 0;
        for (Npc npc : npcs)
            if (npc.alive)
                n++;
        return n;
    }

    public void movePestTo(int index, double x, double y) {
        Pest pest = pests.get(index);
        pest.x = x;
        pest.y = y;
    }

    public void forceLunge(int index, long until) {
        Pest pest = pests.get(index);
        pest.lungeUntil = until;
        pest.nextLunge = until + 5000;
    }

    public synchronized void aim(String name, double x, double y, boolean shot, long now) {
        Hunter hunter = hunter(name);
        if (hunter == null || hunter.fired || over)
            return;
        hunter.aimX = clamp(x, 0, WIDTH);
        hunter.aimY = clamp(y, 0, HEIGHT);
        advanceTo(now);
        if (shot)
            shoot(hunter, now);
    }

    public void advanceTo(long now) {
        if (!started || over)
            return;
        if (lastTick == 0)
            lastTick = now;
        if (travelUntil > 0) {
            if (now >= travelUntil) {
                travelUntil = 0;
                wave++;
                beginWave(now);
            }
            lastTick = now;
            return;
        }
        long dt = now - lastTick;
        if (dt < 0)
            dt = 0;
        if (dt > STEP_CAP_MS)
            dt = STEP_CAP_MS;
        lastTick = now;
        if (dt == 0)
            return;
        step(dt, now);
    }

    private void step(long dt, long now) {
        double seconds = dt / 1000.0;
        double speed = (current != null && current.boss ? 36 : 58) + wave * 4;
        for (Pest pest : pests) {
            if (!pest.alive)
                continue;
            refreshLunge(pest, now);
            Npc target = nearestLiving(pest);
            if (target == null)
                continue;
            double dx = target.x - pest.x;
            double dy = target.y - pest.y;
            double dist = Math.hypot(dx, dy);
            double step = speed * seconds * (now <= pest.lungeUntil && pest.superPest() ? 1.45 : 1);
            if (dist > 0.01 && dist > step) {
                pest.x += dx / dist * step;
                pest.y += dy / dist * step;
            }
            if (dist <= BITE_RANGE && now >= pest.biteReadyAt)
                bite(pest, target, now);
        }
        double walk = 16 * seconds;
        double run = 40 * seconds;
        for (Npc npc : npcs) {
            if (!npc.alive)
                continue;
            npc.running = chased(npc);
            npc.y += npc.running ? run : walk;
            if (npc.y > 505)
                npc.alive = false;
        }
        for (Pest pest : pests) {
            if (pest.alive)
                pest.y = Math.min(520, pest.y + 18 * seconds * 0.35);
        }
        dropOldClips(now);
        if (packCleared())
            finishWave(now);
        if (everyoneFired())
            over = true;
    }

    private void refreshLunge(Pest pest, long now) {
        if (!pest.superPest())
            return;
        if (now < pest.nextLunge)
            return;
        int window = Math.max(220, 680 - wave * 14);
        if (enraged)
            window = Math.max(160, window / 2);
        pest.lungeUntil = now + window;
        int gap = Math.max(480, 1500 - wave * 18);
        pest.nextLunge = pest.lungeUntil + gap;
    }

    private boolean hittable(Pest pest, long now) {
        if (!pest.alive)
            return false;
        if (!pest.superPest())
            return true;
        return now <= pest.lungeUntil;
    }

    private void shoot(Hunter hunter, long now) {
        Pest best = null;
        double bestDist = SHOT_RANGE + 1;
        for (Pest pest : pests) {
            if (!hittable(pest, now))
                continue;
            double dist = Math.hypot(pest.x - hunter.aimX, pest.y - hunter.aimY);
            if (dist <= SHOT_RANGE && dist < bestDist) {
                best = pest;
                bestDist = dist;
            }
        }
        if (best == null) {
            hunter.streak = 0;
            hunter.score = Math.max(0, hunter.score - 5);
            return;
        }
        if (best.scorer == null) {
            best.scorer = hunter.name;
            hunter.score += best.boss ? 1000 : best.superPest() ? 350 : 100;
            hunter.streak++;
            if (hunter.streak % 5 == 0)
                hunter.score += 25;
        }
        best.hits++;
        if (best.hits >= best.hitsNeeded)
            best.alive = false;
        if (packCleared())
            finishWave(now);
    }

    private void bite(Pest pest, Npc npc, long now) {
        pest.biteReadyAt = now + 1300;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("npc", npc.name);
        body.put("scurrier", pest.scurrier);
        body.put("boss", pest.boss);
        body.put("power", npc.power);
        body.put("ability", npc.ability);
        body.put("defense", pest.defense);
        if (npc.weapon != Weapon.NONE || npc.ability >= 4) {
            int total = fightTotal(npc);
            boolean won = fightWins(total, pest.defense);
            body.put("fightTotal", total);
            body.put("fight", won ? "hit" : "miss");
            if (won) {
                pest.alive = false;
                body.put("destiny", null);
                body.put("ferocity", null);
                body.put("eaten", false);
                clips.add(new Clip(now + CLIP_MS, npc.x, npc.y, npc.name, body));
                knockBack(pest, npc);
                return;
            }
        } else {
            body.put("fight", "none");
        }

        int others = pest.scurrier ? 0 : otherLivingWomps(pest);
        int destiny = -1;
        int ferocity;
        int siteBonus = 0;
        if (pest.scurrier) {
            siteBonus = current.site.mosOrPort() ? 2 : 0;
            ferocity = 2 + siteBonus + (pest.superPest() ? 1 : 0);
        } else if (pest.boss) {
            destiny = drawDestiny();
            ferocity = Math.max(0, destiny + pest.bossPip);
        } else {
            destiny = drawDestiny();
            ferocity = wompFerocity(destiny, others, pest.superPest());
        }
        body.put("destiny", destiny < 0 ? null : destiny);
        body.put("others", others);
        body.put("superPip", !pest.scurrier && !pest.boss && pest.superPest() ? 1 : 0);
        body.put("siteBonus", siteBonus);
        body.put("bossPip", pest.boss ? pest.bossPip : 0);
        body.put("ferocity", ferocity);

        int added = npc.ability >= 4 ? drawDestiny() : 0;
        boolean ate = eaten(ferocity, npc.power, npc.ability, added);
        body.put("addedDestiny", npc.ability >= 4 ? added : null);
        body.put("defenderTotal", npc.power + (npc.ability >= 4 ? added : 0));
        body.put("eaten", ate);
        clips.add(new Clip(now + CLIP_MS, npc.x, npc.y, npc.name, body));
        if (ate) {
            npc.alive = false;
            charge(npc);
            if (pest.boss)
                enraged = true;
        }
        knockBack(pest, npc);
    }

    private int fightTotal(Npc npc) {
        if (npc.weapon == Weapon.SABER)
            return drawDestiny() + drawDestiny();
        if (npc.weapon == Weapon.BLASTER)
            return drawDestiny() + 1;
        return npc.power + drawDestiny();
    }

    private void charge(Npc npc) {
        int zone = zoneOwner(npc.x, zones);
        if (zone < 0 || zone >= hunters.size())
            return;
        Hunter hunter = hunters.get(zone);
        if (hunter.fired)
            return;
        hunter.strikes++;
        if (hunter.strikes >= STRIKES_TO_FIRE)
            hunter.fired = true;
    }

    private void knockBack(Pest pest, Npc npc) {
        double dx = pest.x - npc.x;
        double dy = pest.y - npc.y;
        double dist = Math.hypot(dx, dy);
        if (dist < 1) {
            pest.x -= 70;
            return;
        }
        pest.x += dx / dist * 70;
        pest.y += dy / dist * 70;
    }

    private int otherLivingWomps(Pest self) {
        int n = 0;
        for (Pest pest : pests)
            if (pest != self && pest.alive && !pest.scurrier)
                n++;
        return n;
    }

    private boolean chased(Npc npc) {
        for (Pest pest : pests) {
            if (pest.alive && Math.hypot(pest.x - npc.x, pest.y - npc.y) < 200)
                return true;
        }
        return false;
    }

    private Npc nearestLiving(Pest pest) {
        if (pest.boss) {
            for (Npc npc : npcs)
                if (npc.alive)
                    return npc;
            return null;
        }
        Npc best = null;
        double bestDist = Double.MAX_VALUE;
        for (Npc npc : npcs) {
            if (!npc.alive)
                continue;
            double dist = Math.hypot(npc.x - pest.x, npc.y - pest.y);
            if (dist < bestDist) {
                best = npc;
                bestDist = dist;
            }
        }
        return best;
    }

    private boolean packCleared() {
        if (current != null && current.boss) {
            for (Pest pest : pests)
                if (pest.alive)
                    return false;
            return true;
        }
        if (livingNpcs() == 0)
            return true;
        return livingPests() == 0;
    }

    private boolean everyoneFired() {
        if (hunters.isEmpty())
            return false;
        for (Hunter hunter : hunters)
            if (!hunter.fired)
                return false;
        return true;
    }

    private void finishWave(long now) {
        if (over)
            return;
        pests.clear();
        if (everyoneFired()) {
            over = true;
            return;
        }
        travelUntil = now + TRAVEL_MS;
    }

    private void beginWave(long now) {
        zones = Math.max(1, hunters.size());
        current = plan(wave, zones);
        enraged = false;
        npcs.clear();
        pests.clear();
        List<Npc> cast = cast(current);
        npcs.addAll(cast);
        int womps = current.pack - current.scurriers;
        int madeSupers = 0;
        int madeSuperScur = 0;
        for (int i = 0; i < current.pack; i++) {
            boolean scurrier = i >= womps;
            boolean superW = !scurrier && !current.boss && madeSupers < current.superWomps;
            boolean superS = scurrier && madeSuperScur < current.superScurriers;
            if (superW)
                madeSupers++;
            if (superS)
                madeSuperScur++;
            int hits = current.boss ? 8 + current.tier * 3 : (superW || superS) ? (i % 2 == 0 ? 2 : 3) : 1;
            int defense = current.boss ? 8 + current.tier * 2 : scurrier ? 2 : 4;
            int bossPip = current.boss ? 6 + current.tier * 2 : 0;
            double x = i % 2 == 0 ? -30 : WIDTH + 30;
            double y = 70 + rng.nextInt(HEIGHT - 140);
            Pest pest = new Pest(nextPestId++, scurrier, current.boss, hits, defense, bossPip, x, y);
            if (pest.superPest())
                pest.nextLunge = now + 400L + i * 180L;
            pests.add(pest);
        }
    }

    private List<Npc> cast(Plan plan) {
        List<String[]> rows = new ArrayList<>();
        if (plan.boss) {
            rows.add(new String[]{plan.vipName, String.valueOf(plan.vipPower), String.valueOf(plan.vipAbility), plan.vipWeapon.name()});
        } else {
            switch (plan.site) {
                case BEGGARS -> {
                    rows.add(new String[]{"Luke", "2", "3", "NONE"});
                    rows.add(new String[]{"Camie", "1", "2", "NONE"});
                    rows.add(new String[]{"Biggs Darklighter", "2", "2", "NONE"});
                }
                case FARM -> rows.add(new String[]{"Moisture Farmer", "1", "2", "NONE"});
                case LARS -> {
                    rows.add(new String[]{"Owen Lars", "1", "3", "NONE"});
                    rows.add(new String[]{"Beru Lars", "1", "1", "NONE"});
                    rows.add(new String[]{"Owen Lars & Beru Lars", "4", "3", "NONE"});
                }
                case DUNE -> {
                    rows.add(new String[]{"Jawa", "1", "1", "NONE"});
                    rows.add(new String[]{"Moisture Farmer", "1", "2", "NONE"});
                }
                case JAWA -> {
                    rows.add(new String[]{"Jawa", "1", "1", "NONE"});
                    rows.add(new String[]{"Jawa", "1", "1", "NONE"});
                }
                case TUSKEN -> {
                    rows.add(new String[]{"Tusken Raider", "1", "1", "NONE"});
                    rows.add(new String[]{"Tusken Raider", "2", "1", "NONE"});
                }
                case STREET, CITY, DOCK -> rows.add(new String[]{"Corellian", "1", "1", "NONE"});
                case PREFECT -> {
                    rows.add(new String[]{"Stormtrooper", "1", "1", "NONE"});
                    rows.add(new String[]{"Sandtrooper", "2", "1", "NONE"});
                }
                case EISLEY -> {
                    rows.add(new String[]{"Corellian", "1", "1", "NONE"});
                    rows.add(new String[]{"Greedo", "2", "1", "NONE"});
                    rows.add(new String[]{"Wuher", "2", "1", "NONE"});
                }
                default -> rows.add(new String[]{"Moisture Farmer", "1", "2", "NONE"});
            }
            if (plan.wave >= 8)
                rows.add(new String[]{"Luke Skywalker", "3", "4", plan.wave >= 10 ? "BLASTER" : "NONE"});
        }
        int count = plan.boss ? 1 : Math.max(zones, plan.wave == 1 ? 2 : 1);
        count = Math.min(8, count);
        List<String[]> picked = new ArrayList<>();
        for (int i = 0; i < count; i++)
            picked.add(rows.get(i % rows.size()));
        if (!plan.boss && plan.wave >= 8) {
            boolean present = false;
            for (String[] row : picked)
                if ("Luke Skywalker".equals(row[0]))
                    present = true;
            if (!present)
                picked.set(picked.size() - 1, rows.get(rows.size() - 1));
        }
        List<Npc> cast = new ArrayList<>();
        int strips = Math.max(1, zones);
        for (int i = 0; i < picked.size(); i++) {
            String[] row = picked.get(i);
            int strip = plan.boss ? Math.floorMod(plan.wave, strips) : (strips == 1 ? 0 : i % strips);
            double x = strips == 1 ? (i + 0.5) * WIDTH / picked.size() : (strip + 0.5) * WIDTH / strips;
            double y = 150 + (i % 4) * 36;
            cast.add(new Npc(nextNpcId++, row[0], Integer.parseInt(row[1]), Integer.parseInt(row[2]),
                    Weapon.valueOf(row[3]), x, y));
        }
        return cast;
    }

    private int drawDestiny() {
        Integer queued = destinyQueue.poll();
        if (queued != null)
            return queued;
        return SHOE[rng.nextInt(SHOE.length)];
    }

    private void dropOldClips(long now) {
        clips.removeIf(clip -> clip.until < now);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public synchronized Map<String, Object> snapshot(String viewer, long now) {
        advanceTo(now);
        dropOldClips(now);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("matchId", id);
        body.put("host", host);
        body.put("seats", seats);
        body.put("started", started);
        body.put("over", over);
        body.put("wave", wave);
        body.put("enraged", enraged);
        body.put("traveling", travelUntil > now);
        if (current != null) {
            body.put("site", current.site.label);
            body.put("boss", current.boss);
            body.put("tier", current.tier);
        }
        body.put("you", viewer);
        List<Map<String, Object>> people = new ArrayList<>();
        for (Hunter hunter : hunters) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", hunter.name);
            row.put("seat", hunter.seat);
            row.put("score", hunter.score);
            row.put("strikes", hunter.strikes);
            row.put("fired", hunter.fired);
            row.put("x", hunter.aimX);
            row.put("y", hunter.aimY);
            people.add(row);
        }
        body.put("players", people);
        List<Map<String, Object>> npcRows = new ArrayList<>();
        for (Npc npc : npcs) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", npc.id);
            row.put("name", npc.name);
            row.put("power", npc.power);
            row.put("ability", npc.ability);
            row.put("weapon", npc.weapon.name());
            row.put("x", npc.x);
            row.put("y", npc.y);
            row.put("alive", npc.alive);
            row.put("running", npc.running);
            row.put("zone", zoneOwner(npc.x, zones));
            npcRows.add(row);
        }
        body.put("npcs", npcRows);
        List<Map<String, Object>> pestRows = new ArrayList<>();
        int alive = 0;
        for (Pest pest : pests) {
            if (pest.alive)
                alive++;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", pest.id);
            row.put("x", pest.x);
            row.put("y", pest.y);
            row.put("alive", pest.alive);
            row.put("scurrier", pest.scurrier);
            row.put("boss", pest.boss);
            row.put("hitsNeeded", pest.hitsNeeded);
            row.put("hits", pest.hits);
            row.put("lunging", pest.superPest() && now <= pest.lungeUntil);
            row.put("defense", pest.defense);
            pestRows.add(row);
        }
        body.put("pests", pestRows);
        body.put("remaining", alive);
        List<Map<String, Object>> clipRows = new ArrayList<>();
        for (Clip clip : clips) {
            Map<String, Object> row = new LinkedHashMap<>(clip.body);
            row.put("x", clip.x);
            row.put("y", clip.y);
            row.put("until", clip.until);
            clipRows.add(row);
        }
        body.put("clips", clipRows);
        body.put("note", "Luke's T-16 bullseyes a womp rat on its own. This aim is the parody: vehicles and creatures do not fight.");
        return body;
    }
}
