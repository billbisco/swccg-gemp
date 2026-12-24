package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Phase;

import java.util.List;

import static com.gempukku.swccgo.common.Side.DARK;
import static com.gempukku.swccgo.common.Side.LIGHT;
import static com.gempukku.swccgo.watch.LookMove.action;
import static com.gempukku.swccgo.watch.LookMove.number;
import static com.gempukku.swccgo.watch.LookMove.passUntil;
import static com.gempukku.swccgo.watch.LookMove.pick;
import static com.gempukku.swccgo.watch.LookMove.use;

/** Every look check on the gallery page. To add one, add it here and to LookChecksTests. */
public final class LookChecks {
    private static final List<LookCheck> ALL = List.of(
            frozenAssets(),
            besieged(),
            retractTheBridge());

    private LookChecks() {
    }

    public static List<LookCheck> all() {
        return ALL;
    }

    public static LookCheck byId(String id) {
        for (LookCheck check : ALL)
            if (check.id().equals(id))
                return check;
        return null;
    }

    private static LookCheck frozenAssets() {
        return LookCheck.of("frozen-assets", "Frozen Assets", "5_23")
                .why("It sits in the middle of the opponent's Force Pile: the Force under it can be lost but not used, "
                        + "and new Force goes on top. The page has to show three things in one pile.")
                .playedBy(LIGHT)
                .light("frozenAssets", "5_23")
                .arrange(table -> {
                    table.hand("frozenAssets");
                    table.force(DARK, 5);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Click Frozen Assets in your hand and pick \"Deploy on top of opponent's Force Pile\".",
                        use(LIGHT, "frozenAssets", "on top of opponent's Force Pile"))
                .step("Pass until your opponent has activated Force (they activate 3 by themselves).",
                        passUntil(LIGHT, DARK, Phase.ACTIVATE),
                        action(DARK, "Activate Force"),
                        number(DARK, "Force to activate", 3),
                        passUntil(LIGHT, DARK, Phase.CONTROL))
                .step("Pass until it is your own turn again.",
                        passUntil(LIGHT, LIGHT, Phase.ACTIVATE))
                .shouldSee("After step 1: the opponent's Force Pile shows Frozen Assets face up, with 5 frozen Force under it and 0 Force to use.",
                        "You can point at Frozen Assets there and read it.",
                        "After step 2: 3 usable Force lie on top of Frozen Assets, 5 are still frozen under it.",
                        "After step 3: Frozen Assets is in your Lost Pile and the opponent has one normal Force Pile of 8.");
    }

    private static LookCheck besieged() {
        return LookCheck.of("besieged", "Besieged", "2_117")
                .why("Characters inside a captured starship fight a battle with characters standing next to it. "
                        + "Captured cards are normally greyed out and cannot battle.")
                .playedBy(DARK)
                .startingLocations("6_87", "1_282")
                .light("falcon", "1_143").light("han", "1_11").light("chewie", "2_3")
                .dark("besieged", "2_117").dark("destroyer", "2_155").dark("launchBay", "4_165").dark("tractorBeam", "2_115")
                .dark("vader", "1_168").dark("trooper", "1_194")
                .arrange(table -> {
                    table.at(table.darkStart(), "destroyer");
                    table.attach("destroyer", "tractorBeam");
                    table.locations("launchBay");
                    table.at(table.darkStart(), "falcon");
                    table.pilot("falcon", "han", "chewie");
                    table.captureStarship("falcon", "launchBay");
                    table.at("launchBay", "vader", "trooper");
                    table.hand("besieged");
                    table.force(DARK, 8);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Besieged in your hand and deploy it on the captured Millennium Falcon.",
                        use(DARK, "besieged", "Deploy"),
                        pick(DARK, "where to deploy", "falcon"))
                .step("Go to your battle phase. Click Besieged, choose \"Initiate Besieged battle\", then choose Darth Vader and the stormtrooper.",
                        passUntil(DARK, DARK, Phase.BATTLE),
                        use(DARK, "besieged", "Initiate Besieged battle"),
                        pick(DARK, "Choose characters to participate", "vader", "trooper"))
                .shouldSee("Han and Chewbacca are aboard the Falcon at the Launch Bay the whole time, and you can see both cards.",
                        "After step 1: Besieged is attached to the Falcon.",
                        "After step 2: a battle window opens with Vader and the stormtrooper on one side and Han and Chewbacca on the other. "
                                + "The Falcon and the Star Destroyer are not in the battle.",
                        "The power totals count only those four characters.");
    }

    private static LookCheck retractTheBridge() {
        return LookCheck.of("retract-the-bridge", "Retract The Bridge", "2_138")
                .why("Whole sites change places, with everybody standing on them.")
                .playedBy(DARK)
                .light("trashCompactor", "1_125").light("luke", "1_19")
                .dark("retract", "2_138").dark("core", "1_283").dark("corridor", "1_284").dark("warRoom", "1_287")
                .dark("vader", "1_168").dark("tarkin", "1_179")
                .arrange(table -> {
                    table.locations("core", "corridor", "warRoom", "trashCompactor");
                    table.at("corridor", "vader");
                    table.at("warRoom", "tarkin");
                    table.at("trashCompactor", "luke");
                    table.hand("retract");
                    table.force(DARK, 6);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Retract The Bridge in your hand and choose \"Rearrange interior Death Star sites\".",
                        use(DARK, "retract", "Rearrange interior Death Star sites"))
                .step("Choose the new order from left to right: Trash Compactor, War Room, Detention Block Corridor, Central Core.",
                        pick(DARK, "Choose sites in order", "trashCompactor"),
                        pick(DARK, "Choose next site", "warRoom"),
                        pick(DARK, "Choose next site", "corridor"))
                .shouldSee("The four Death Star sites now stand in the order you chose.",
                        "Luke is still at the Trash Compactor, Tarkin at the War Room and Vader at the Detention Block Corridor.",
                        "No site is shown twice, no gap is left, and the other locations have not moved.",
                        "You used 4 Force, and Retract The Bridge is in your Lost Pile.");
    }
}
