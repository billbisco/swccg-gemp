package com.gempukku.swccgo.sabacc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The eight dealer lists. A copy is returned so a hand can shuffle it. */
public final class SabaccDecks {
    private static final Map<String, List<SabaccCard>> DECKS = new LinkedHashMap<>();

    static {
        deck("R'kik D'nec, Hero Of The Dune Sea", new Pile()
                .add("Tatooine: Dune Sea", 0).add("Tatooine: Jawa Camp", 0).add("Tatooine: Jawa Canyon", 0)
                .add("Tatooine: Desert", 0, 2).add("Sandcrawler: Loading Bay", 0, 2)
                .add("R'kik D'nec", 1).add("Het Nkik", 3).add("Kalit", 2).add("Jawa", 3, 3)
                .add("Sandcrawler", 2, 2).add("Kalit's Sandcrawler", 2).add("Luke's X-34 Landspeeder", 3)
                .add("Jawa Siesta", 3).add("Magnetic Suction Tube", 3, 3).add("Jawa Ion Gun", 3, 3)
                .add("Electrobinoculars", 3).add("Restraining Bolt", 6, 2)
                .add("R2-D2 (Artoo-Detoo)", 2).add("Artoo, Brave Little Droid", 6)
                .add("Dune Sea Sabacc", 5).add("Utinni!", 4, 3).add("Droid Shutdown", 6, 2).add("Out Of Commission", 5, 2));
        deck("Iasa, The Traitor Of Jawa Canyon", new Pile()
                .add("Tatooine: Jawa Camp", 0).add("Tatooine: Jawa Canyon", 0).add("Tatooine: Desert", 0, 2)
                .add("Iasa", 1).add("Dathcha", 2).add("Wittin", 2).add("Jawa", 3, 3)
                .add("Sandcrawler", 2, 2).add("Jawa Pack", 3).add("Magnetic Suction Tube", 3, 3).add("Jawa Blaster", 4, 3)
                .add("Dune Sea Sabacc", 5).add("Utinni!", 4, 3).add("Dead Jawa", 5, 2).add("Trooper Charge", 6, 2));
        deck("Sergeant Doallyn", new Pile()
                .add("Tatooine: Jabba's Palace", 0).add("Audience Chamber", 0).add("Entrance Cavern", 0).add("Tatooine: Desert", 0, 2)
                .add("Sergeant Doallyn", 4).add("Max Rebo", 2).add("Oola", 3).add("Yarna d'al' Gargan", 6).add("Elom", 4, 3)
                .add("Blaster Rifle", 3, 3).add("Leia's Sporting Blaster", 5).add("Han's Dice", 3, 3)
                .add("Jabba's Palace Sabacc", 3).add("Utinni!", 4, 3).add("Droid Shutdown", 6, 2).add("Out Of Commission", 5, 2));
        deck("Vedain", new Pile()
                .add("Audience Chamber", 0).add("Rancor Pit", 0).add("Dungeon", 0).add("Tatooine: Desert", 0, 2)
                .add("Vedain", 2).add("Klaatu", 3).add("Ree-Yees", 3).add("Nikto", 3, 3).add("Gamorrean Guard", 2, 3)
                .add("Gamorrean Ax", 4, 3).add("Blaster Rifle", 3, 3).add("Jabba's Palace Sabacc", 3)
                .add("Utinni!", 4, 3).add("Dead Jawa", 5, 2).add("Trooper Charge", 6, 2));
        deck("Sergeant Hollis", new Pile()
                .add("Hoth: Echo Corridor", 0).add("Hoth: Echo Docking Bay", 0).add("Hoth: Echo Med Lab", 0)
                .add("Sergeant Hollis", 3).add("Luke Skywalker", 1).add("Han Solo", 1).add("Echo Base Trooper", 3, 3)
                .add("Blaster Rifle", 3, 3).add("Echo Base Trooper Rifle", 3, 3).add("Trooper Sabacc", 4)
                .add("Echo Trooper Backpack", 5, 2).add("Droid Shutdown", 6, 2).add("Out Of Commission", 5, 2));
        deck("Trooper Davin Felth", new Pile()
                .add("Death Star: Level 4 Military Corridor", 0).add("Death Star: Conference Room", 0).add("Tatooine: Desert", 0, 2)
                .add("Trooper Davin Felth", 2).add("Darth Vader", 1).add("Grand Moff Tarkin", 1).add("Stormtrooper", 1, 3)
                .add("Blaster Rifle", 3, 3).add("Imperial Blaster", 3, 3).add("E-web Blaster", 5, 2).add("Trooper Sabacc", 4)
                .add("Stormtrooper Backpack", 5, 2).add("Trooper Charge", 6, 2).add("Trooper Assault", 5, 2));
        deck("Lando Light", new Pile()
                .add("Cloud City: Casino", 0).add("Cloud City: Downtown Plaza", 0).add("Cloud City: Guest Quarters", 0).add("Cloud City: Carbonite Chamber", 0)
                .add("Lando Calrissian", 1).add("Lobot", 1).add("Weather Vane", 4).add("Cloud City Trooper", 3, 3)
                .add("Lando's Blaster Rifle", 3).add("Blaster Rifle", 3, 3).add("Han's Dice", 3, 3).add("Cloud City Sabacc", 3)
                .add("Collision!", 4, 3).add("Out Of Commission", 5, 2).add("Droid Shutdown", 6, 2));
        deck("Lando Dark", new Pile()
                .add("Cloud City: Casino", 0).add("Cloud City: Downtown Plaza", 0).add("Cloud City: Carbonite Chamber", 0).add("Cloud City: Chasm Walkway", 0)
                .add("Lando Calrissian", 1).add("Lobot", 1).add("Weather Vane", 4).add("Ugnaught", 3, 3).add("Cloud City Trooper", 3, 3)
                .add("Blaster Rifle", 3, 3).add("Cloud City Sabacc", 3).add("Utinni!", 4, 3).add("Trooper Charge", 6, 2).add("Trooper Assault", 5, 2));
    }

    private SabaccDecks() {
    }

    public static List<SabaccCard> copy(String name) {
        List<SabaccCard> cards = DECKS.get(name);
        if (cards == null)
            return List.of();
        return new ArrayList<>(cards);
    }

    public static String libraryKey(String sabacc, String side) {
        boolean light = "Light".equals(side);
        if ("Dune Sea".equals(sabacc))
            return light ? "R'kik D'nec, Hero Of The Dune Sea" : "Iasa, The Traitor Of Jawa Canyon";
        if ("Jabba's Palace".equals(sabacc))
            return light ? "Sergeant Doallyn" : "Vedain";
        if ("Trooper".equals(sabacc))
            return light ? "Sergeant Hollis" : "Trooper Davin Felth";
        return light ? "Lando Light" : "Lando Dark";
    }

    public static String dealerKey(String sabacc, String side) {
        return libraryKey(sabacc, "Light".equals(side) ? "Dark" : "Light");
    }

    public static List<String> libraryNames(String side) {
        if ("Light".equals(side))
            return List.of("R'kik D'nec, Hero Of The Dune Sea", "Sergeant Doallyn", "Sergeant Hollis", "Lando Calrissian");
        return List.of("Iasa, The Traitor Of Jawa Canyon", "Vedain", "Trooper Davin Felth", "Lando Calrissian");
    }

    public static String libraryLookup(String shownName, String side) {
        if ("Lando Calrissian".equals(shownName))
            return "Light".equals(side) ? "Lando Light" : "Lando Dark";
        return shownName;
    }

    private static void deck(String name, Pile pile) {
        DECKS.put(name, pile.cards);
    }

    private static final class Pile {
        private final List<SabaccCard> cards = new ArrayList<>();

        private Pile add(String name, int destiny) {
            cards.add(new SabaccCard(name, destiny));
            return this;
        }

        private Pile add(String name, int destiny, int count) {
            for (int i = 0; i < count; i++)
                cards.add(new SabaccCard(name, destiny));
            return this;
        }
    }
}
