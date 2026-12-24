package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;

import java.util.List;

import static com.gempukku.swccgo.common.Side.DARK;
import static com.gempukku.swccgo.common.Side.LIGHT;
import static com.gempukku.swccgo.watch.LookMove.action;
import static com.gempukku.swccgo.watch.LookMove.choose;
import static com.gempukku.swccgo.watch.LookMove.endPhase;
import static com.gempukku.swccgo.watch.LookMove.number;
import static com.gempukku.swccgo.watch.LookMove.passUntil;
import static com.gempukku.swccgo.watch.LookMove.pick;
import static com.gempukku.swccgo.watch.LookMove.use;

/** Every look check on the gallery page. To add one, add it here and to LookChecksTests. */
public final class LookChecks {
    private static final List<LookCheck> ALL = List.of(
            frozenAssets(),
            besieged(),
            retractTheBridge(),
            heartOfTheChasm(),
            laserGate(),
            accessDenied(),
            restrictedAccess(),
            cyborgConstruct(),
            localTrouble(),
            throughTheForce(),
            combinedAttack(),
            targetingComputer(),
            buryingMines(),
            captiveFury(),
            frozenAssetsBattleDamage(),
            restrictedAccessBetweenSites(),
            heartOfTheChasmWithACardBetween(),
            cyborgConstructExamine(),
            tightSqueeze(),
            attackRun(),
            setYourCourse(),
            landingClaw(),
            doubleAgent(),
            slipSlidingAway(),
            securityTower(),
            carboniteCaptive(),
            convertedSite(),
            elisHelrot(),
            undercoverSpy(),
            speederBikeFollows(),
            jediArchives());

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

    private static LookCheck heartOfTheChasm() {
        return LookCheck.of("heart-of-the-chasm", "Heart Of The Chasm", "5_143")
                .why("Like Retract The Bridge, but for Cloud City: sites change places with everybody on them.")
                .playedBy(DARK)
                .light("lando", "5_5")
                .dark("heart", "5_143").dark("chamber", "5_166").dark("dining", "5_168").dark("corridor", "5_171")
                .dark("vader", "1_168")
                .arrange(table -> {
                    table.locations("chamber", "dining", "corridor");
                    table.at("chamber", "vader");
                    table.at("corridor", "lando");
                    table.hand("heart");
                    table.force(DARK, 6);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Heart Of The Chasm in your hand and choose \"Rearrange interior Cloud City sites\".",
                        use(DARK, "heart", "Rearrange interior Cloud City sites"))
                .step("Choose the new order from left to right: Carbonite Chamber, Lower Corridor, Dining Room, Chasm Walkway.",
                        pick(DARK, "Choose sites in order", "chamber"),
                        pick(DARK, "Choose next site", "corridor"),
                        pick(DARK, "Choose next site", "dining"))
                .shouldSee("The four Cloud City sites now stand in the order you chose.",
                        "Vader is still at the Carbonite Chamber and Lando at the Lower Corridor.",
                        "No site is shown twice, no gap is left, and Tatooine: Marketplace has not moved.");
    }

    private static LookCheck laserGate() {
        return LookCheck.of("laser-gate", "Laser Gate", "2_113")
                .why("It stands between two sites, not at one of them.")
                .playedBy(DARK)
                .light("luke", "1_19").light("trooper", "1_28")
                .dark("gate", "2_113").dark("corridor", "1_284").dark("warRoom", "1_287")
                .arrange(table -> {
                    table.locations("corridor", "warRoom");
                    table.at("corridor", "luke", "trooper");
                    table.hand("gate");
                    table.force(DARK, 6);
                    table.force(LIGHT, 6);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Laser Gate in your hand, then choose the Detention Block Corridor and the War Room.",
                        use(DARK, "gate", "Deploy"),
                        pick(DARK, "Choose", "corridor"),
                        pick(DARK, "Choose", "warRoom"))
                .step("Pass until your opponent has moved in their move phase (Luke moves by himself).",
                        passUntil(DARK, LIGHT, Phase.MOVE),
                        use(LIGHT, "luke", "Move"),
                        pick(LIGHT, "Choose", "warRoom"),
                        passUntil(DARK, LIGHT, Phase.DRAW))
                .shouldSee("After step 1: Laser Gate stands on its own in the row of sites, between the two sites, and you can read it.",
                        "After step 2: Luke is at the War Room, on the other side of the gate. The Rebel trooper is still at the Detention Block Corridor.",
                        "Laser Gate has not moved.");
    }

    private static LookCheck accessDenied() {
        return LookCheck.of("access-denied", "Access Denied", "5_15")
                .why("It stands between two sites, and the opponent pays 1 Force more to pass it.")
                .playedBy(LIGHT)
                .light("accessDenied", "5_15")
                .dark("corridor", "1_284").dark("warRoom", "1_287").dark("vader", "1_168")
                .arrange(table -> {
                    table.locations("corridor", "warRoom");
                    table.at("corridor", "vader");
                    table.hand("accessDenied");
                    table.force(LIGHT, 6);
                    table.force(DARK, 6);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Click Access Denied in your hand, choose to deploy it between two sites, then choose the Detention Block Corridor and the War Room.",
                        use(LIGHT, "accessDenied", "between"),
                        pick(LIGHT, "Choose", "corridor"),
                        pick(LIGHT, "Choose", "warRoom"))
                .step("Pass until your opponent has moved in their move phase (Vader moves by himself).",
                        passUntil(LIGHT, DARK, Phase.MOVE),
                        use(DARK, "vader", "Move"),
                        pick(DARK, "Choose", "warRoom"),
                        passUntil(LIGHT, DARK, Phase.DRAW))
                .shouldSee("After step 1: Access Denied stands between the two sites and you can read it.",
                        "After step 2: Vader is at the War Room, and your opponent used 2 Force for that move instead of 1.");
    }

    private static LookCheck restrictedAccess() {
        return LookCheck.of("restricted-access", "Restricted Access", "5_122")
                .why("An 'insert' card: it hides face up in the middle of a face-down Reserve Deck and jumps out when it reaches the top.")
                .playedBy(DARK)
                .dark("restrictedAccess", "5_122").dark("corridor", "1_284").dark("warRoom", "1_287")
                .arrange(table -> {
                    table.locations("corridor", "warRoom");
                    table.hand("restrictedAccess");
                    table.force(DARK, 3);
                    table.reserve(DARK, 2);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Restricted Access in your hand and choose \"Insert face up in your Reserve Deck\".",
                        use(DARK, "restrictedAccess", "nsert"))
                .step("Pass until your next turn.",
                        passUntil(DARK, DARK, Phase.ACTIVATE))
                .step("Activate as much Force as you can.",
                        action(DARK, "Activate Force"),
                        number(DARK, "Force to activate", 2),
                        passUntil(DARK, DARK, Phase.CONTROL))
                .shouldSee("After step 1: the card is gone from your hand. Your Reserve Deck still says 2, because an inserted card is not counted. If the inserted card happens to be on top, it is shown face up.",
                        "After step 3, once Restricted Access reaches the top of the Reserve Deck, it has been revealed and put in your Lost Pile.",
                        "The Reserve Deck and the Force Pile show the right number of cards afterwards.");
    }

    private static LookCheck cyborgConstruct() {
        return LookCheck.of("cyborg-construct", "Cyborg Construct", "5_13")
                .why("Cards lie face down under a character and can be deployed from there as if from hand.")
                .playedBy(LIGHT)
                .light("construct", "5_13").light("lobot", "5_6").light("luke", "1_19").light("han", "1_11")
                .arrange(table -> {
                    table.at(table.lightStart(), "lobot");
                    table.attach("lobot", "construct");
                    table.hand("luke", "han");
                    table.force(LIGHT, 8);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Click Cyborg Construct (on Lobot), choose \"'Store' a card from hand\" and choose Luke.",
                        use(LIGHT, "construct", "'Store' a card from hand"),
                        pick(LIGHT, "", "luke"))
                .step("Now deploy Luke from under Cyborg Construct to the Chasm Walkway.",
                        use(LIGHT, "luke", "Deploy"),
                        pick(LIGHT, "where to deploy", "light-start"))
                .shouldSee("After step 1: one card lies face down with Cyborg Construct on Lobot, and only Han is left in your hand.",
                        "In step 2 you can find Luke and deploy him, although he is not in your hand.",
                        "After step 2: Luke stands at the Chasm Walkway face up, and nothing is left under Cyborg Construct.");
    }

    private static LookCheck localTrouble() {
        return LookCheck.of("local-trouble", "Local Trouble", "1_256")
                .why("A battle in which only the chosen characters take part, while others stand at the same site and watch.")
                .playedBy(DARK)
                .light("luke", "1_19").light("bystander", "1_28")
                .dark("localTrouble", "1_256").dark("cantina", "1_290").dark("first", "1_194").dark("second", "1_194").dark("garindan", "1_177")
                .arrange(table -> {
                    table.locations("cantina");
                    table.at("cantina", "first", "second", "garindan", "luke", "bystander");
                    table.hand("localTrouble");
                    table.force(DARK, 5);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Pass to end your deploy phase. When you are asked at the start of the battle phase, click Local Trouble in your hand.",
                        endPhase(DARK),
                        use(DARK, "localTrouble", "Local Trouble"))
                .step("Choose the two Stormtroopers, then choose Luke.",
                        pick(DARK, "two Stormtroopers", "first", "second"),
                        pick(DARK, "opponent's character", "luke"))
                .shouldSee("A battle starts at the Cantina with only the two Stormtroopers and Luke in it.",
                        "Garindan and the Rebel trooper are still at the Cantina, but outside the battle.",
                        "The power totals count only the three characters in the battle.");
    }

    private static LookCheck throughTheForce() {
        return LookCheck.of("through-the-force", "Through The Force Things You Will See", "4_64")
                .why("A pile that is always face down now has face-up cards in it.")
                .playedBy(LIGHT)
                .light("things", "4_64").light("luke", "1_19").light("leia", "1_17").light("han", "1_11")
                .arrange(table -> {
                    table.hand("things");
                    table.skipTo(LIGHT, Phase.MOVE);
                    table.reserve(LIGHT, 0);
                    table.onTopOf(Zone.USED_PILE, "luke", "leia", "han");
                })
                .step("Pass until the end of your draw phase. When you are asked, click Through The Force Things You Will See in your hand.",
                        endPhase(LIGHT),
                        endPhase(LIGHT),
                        use(LIGHT, "things", "face up on Reserve Deck"))
                .step("Pass until your next turn and activate 1 Force.",
                        passUntil(LIGHT, LIGHT, Phase.ACTIVATE),
                        action(LIGHT, "Activate Force"),
                        number(LIGHT, "Force to activate", 1),
                        passUntil(LIGHT, LIGHT, Phase.CONTROL))
                .shouldSee("After step 1: your Used Pile is empty and the top card of your Reserve Deck is shown face up (Luke, Leia or Han).",
                        "After step 2: the card you activated lies face down on your Force Pile, and the next face-up card shows on the Reserve Deck.");
    }

    private static LookCheck combinedAttack() {
        return LookCheck.of("combined-attack", "Combined Attack", "1_75")
                .why("Two weapons on two starships fire as one: both draws are added up before anything is hit.")
                .playedBy(LIGHT)
                .startingLocations("6_87", "1_282")
                .light("combinedAttack", "1_75").light("firstXwing", "1_146").light("secondXwing", "1_146")
                .light("firstCannon", "7_162").light("secondCannon", "7_162")
                .light("firstDraw", "9_62").light("secondDraw", "9_62")
                .dark("tie", "1_304").dark("otherTie", "1_304")
                .arrange(table -> {
                    table.at(table.darkStart(), "firstXwing", "secondXwing", "tie", "otherTie");
                    table.attach("firstXwing", "firstCannon");
                    table.attach("secondXwing", "secondCannon");
                    table.hand("combinedAttack");
                    table.force(LIGHT, 8);
                    table.onTopOf(Zone.RESERVE_DECK, "firstDraw", "secondDraw");
                    table.skipTo(LIGHT, Phase.BATTLE);
                })
                .step("Click the Dantooine system and initiate a battle there.",
                        use(LIGHT, "dark-start", "Initiate battle"))
                .step("Click Combined Attack in your hand, choose a TIE/ln, then choose both X-wing Laser Cannons.",
                        use(LIGHT, "combinedAttack", "Combine"),
                        pick(LIGHT, "Choose opponent's starship", "tie"),
                        pick(LIGHT, "Choose two or more starship weapons", "firstCannon", "secondCannon"))
                .shouldSee("Both weapons fire at that TIE, one after the other, and two destiny cards are shown.",
                        "The message box adds the two draws together before it says whether the target is hit.",
                        "The battle goes on afterwards and nothing stays highlighted.");
    }

    private static LookCheck targetingComputer() {
        return LookCheck.of("targeting-computer", "Targeting Computer", "1_39")
                .why("One weapon fires twice, and you choose whether the two shots count one by one or together.")
                .playedBy(LIGHT)
                .startingLocations("6_87", "1_282")
                .light("computer", "1_39").light("xwing", "1_146").light("cannon", "7_162")
                .light("firstDraw", "9_62").light("secondDraw", "9_62")
                .dark("tie", "1_304").dark("otherTie", "1_304")
                .arrange(table -> {
                    table.at(table.darkStart(), "xwing", "tie", "otherTie");
                    table.attach("xwing", "cannon", "computer");
                    table.force(LIGHT, 8);
                    table.onTopOf(Zone.RESERVE_DECK, "firstDraw", "secondDraw");
                    table.skipTo(LIGHT, Phase.BATTLE);
                })
                .step("Click the Dantooine system and initiate a battle there.",
                        use(LIGHT, "dark-start", "Initiate battle"))
                .step("Click Targeting Computer, choose \"Fire a weapon twice\", then \"Combined\", then choose a TIE.",
                        use(LIGHT, "computer", "Fire a weapon twice"),
                        choose(LIGHT, "", "Combined"),
                        pick(LIGHT, "Choose target", "tie"))
                .shouldSee("Targeting Computer and the cannon are both on the X-wing and you can read both.",
                        "Two destiny cards are shown. 1 is taken from each.",
                        "The two are added up, and that TIE is hit or lost; the other TIE is not touched.");
    }

    private static LookCheck buryingMines() {
        return LookCheck.of("burying-mines", "Burying mines (Appendix C)", "1_322", "1_186")
                .why("A mine lies face down under a site until somebody walks into it.")
                .playedBy(DARK)
                .light("walker", "1_28").light("friend", "1_28")
                .dark("droid", "1_186").dark("mine", "1_322")
                .arrange(table -> {
                    table.at(table.darkStart(), "droid", "friend");
                    table.hand("mine");
                    table.hand("walker");
                    table.force(DARK, 4);
                    table.force(LIGHT, 4);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Tatooine: Marketplace and choose \"Bury card under site\", then choose the Timer Mine.",
                        use(DARK, "dark-start", "Bury card under site"))
                .step("Pass until your opponent has deployed (a Rebel trooper walks in by himself).",
                        passUntil(DARK, LIGHT, Phase.DEPLOY),
                        use(LIGHT, "walker", "Deploy"),
                        pick(LIGHT, "where to deploy", "dark-start"),
                        passUntil(DARK, LIGHT, Phase.BATTLE))
                .shouldSee("After step 1: one card lies face down under the Marketplace. You may look at it, your opponent may not.",
                        "After step 2: the mine is turned up and explodes, a destiny is drawn, and one Rebel trooper is lost.",
                        "Nothing is left under the Marketplace, and the mine is in your Lost Pile.");
    }

    private static LookCheck captiveFury() {
        return LookCheck.of("captive-fury", "Captive Fury", "5_36")
                .why("A captive, normally greyed out on his captor, stands up and fights.")
                .playedBy(LIGHT)
                .light("fury", "5_36").light("chewie", "2_3")
                .dark("boba", "5_91")
                .arrange(table -> {
                    table.at(table.lightStart(), "boba", "chewie");
                    table.capture("chewie", "boba");
                    table.hand("fury");
                    table.force(LIGHT, 5);
                    table.skipTo(LIGHT, Phase.BATTLE);
                })
                .step("Click Captive Fury in your hand, choose \"Initiate battle with escorted captives\", then the Chasm Walkway and Chewbacca.",
                        use(LIGHT, "fury", "Initiate battle with escorted captives"),
                        pick(LIGHT, "", "light-start"),
                        pick(LIGHT, "Choose escorted captives", "chewie"))
                .shouldSee("Before: Chewbacca is attached to Boba Fett as a captive.",
                        "After: a battle starts. Chewbacca is a separate card next to Boba Fett, no longer attached to him.",
                        "Chewbacca is still drawn on the opponent's side of the site. That is how it was made; say so if you find it confusing.",
                        "Chewbacca's power is counted for you.");
    }

    private static LookCheck frozenAssetsBattleDamage() {
        return LookCheck.of("frozen-assets-battle-damage", "Frozen Assets: paying battle damage", "5_23")
                .why("Frozen Force may be lost, and then you click Frozen Assets itself, because the cards under it cannot be seen. "
                        + "If it does not light up, the player is stuck.")
                .playedBy(DARK)
                .light("frozenAssets", "5_23").light("luke", "1_19").light("han", "1_11")
                .dark("trooper", "1_194")
                .arrange(table -> {
                    table.at(table.lightStart(), "luke", "han", "trooper");
                    table.hand("frozenAssets");
                    table.force(LIGHT, 6);
                    table.force(DARK, 5);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Pass until your opponent has started a battle (they play Frozen Assets on your Force Pile first, all by themselves).",
                        use(LIGHT, "frozenAssets", "on top of opponent's Force Pile"),
                        passUntil(DARK, LIGHT, Phase.BATTLE),
                        use(LIGHT, "light-start", "Initiate battle"))
                .step("Pass until you are asked to pay battle damage. Click Frozen Assets, on your Force Pile, to pay 1. Click it once more.",
                        pick(DARK, "", "frozenAssets"),
                        pick(DARK, "", "frozenAssets"))
                .shouldSee("After step 1: Frozen Assets lies face up on your Force Pile with 5 under it.",
                        "When you have to pay battle damage, Frozen Assets lights up with the other cards you may lose.",
                        "After step 2: each click took 1 card from under Frozen Assets, so 3 are left under it. The rest of the damage is paid from your Reserve Deck.",
                        "Frozen Assets itself is still on the pile.");
    }

    private static LookCheck restrictedAccessBetweenSites() {
        return LookCheck.of("restricted-access-between", "Restricted Access: between two sites", "5_122")
                .why("It has a place of its own in the row of sites. A new site beside it must not push it to the wrong side.")
                .playedBy(DARK)
                .light("luke", "1_19").light("trooper", "1_28")
                .dark("restrictedAccess", "5_122").dark("corridor", "1_284").dark("warRoom", "1_287").dark("conference", "2_144")
                .arrange(table -> {
                    table.locations("corridor", "warRoom");
                    table.at("corridor", "luke", "trooper");
                    table.hand("restrictedAccess", "conference");
                    table.force(DARK, 6);
                    table.force(LIGHT, 6);
                    table.skipTo(DARK, Phase.DEPLOY);
                })
                .step("Click Restricted Access in your hand, choose to deploy it between two sites, then choose the Detention Block Corridor and the War Room.",
                        use(DARK, "restrictedAccess", "between"),
                        pick(DARK, "Choose", "corridor"),
                        pick(DARK, "Choose", "warRoom"))
                .step("Deploy the Conference Room to the right of the War Room.",
                        use(DARK, "conference", "Deploy"),
                        pick(DARK, "", "warRoom"),
                        choose(DARK, "", "Right"))
                .step("Pass until your opponent has moved in their move phase (Luke moves by himself).",
                        passUntil(DARK, LIGHT, Phase.MOVE),
                        use(LIGHT, "luke", "Move"),
                        pick(LIGHT, "Choose", "conference"),
                        passUntil(DARK, LIGHT, Phase.DRAW))
                .shouldSee("After step 1: Restricted Access stands alone between the two sites, with nobody on it, and you can read it.",
                        "After step 2: from left to right: War Room, Conference Room, Restricted Access, Detention Block Corridor.",
                        "After step 3: Luke is at the Conference Room and your opponent used 2 Force. The Rebel trooper is still at the Detention Block Corridor.");
    }

    private static LookCheck heartOfTheChasmWithACardBetween() {
        return LookCheck.of("heart-of-the-chasm-between", "Heart Of The Chasm with a card between two sites", "5_143", "5_15")
                .why("The sites change places while Access Denied stands between two of them.")
                .playedBy(DARK)
                .light("lando", "5_5").light("accessDenied", "5_15")
                .dark("heart", "5_143").dark("chamber", "5_166").dark("dining", "5_168").dark("corridor", "5_171")
                .dark("vader", "1_168")
                .arrange(table -> {
                    table.locations("chamber", "dining", "corridor");
                    table.at("chamber", "vader");
                    table.at("corridor", "lando");
                    table.hand("heart", "accessDenied");
                    table.force(DARK, 6);
                    table.force(LIGHT, 6);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Pass until your next deploy phase (your opponent deploys Access Denied between the Carbonite Chamber and the Dining Room by themselves).",
                        use(LIGHT, "accessDenied", "between"),
                        pick(LIGHT, "Choose", "chamber"),
                        pick(LIGHT, "Choose", "dining"),
                        passUntil(DARK, DARK, Phase.DEPLOY))
                .step("Click Heart Of The Chasm in your hand, choose \"Rearrange interior Cloud City sites\", then choose the order Lower Corridor, Dining Room, Carbonite Chamber, Chasm Walkway.",
                        use(DARK, "heart", "Rearrange interior Cloud City sites"),
                        pick(DARK, "Choose sites in order", "corridor"),
                        pick(DARK, "Choose next site", "dining"),
                        pick(DARK, "Choose next site", "chamber"))
                .shouldSee("After step 1: Access Denied stands between the Carbonite Chamber and the Dining Room.",
                        "After step 2: the sites stand in the order you chose, Vader is still at the Carbonite Chamber and Lando at the Lower Corridor.",
                        "Access Denied is still on the table, between two sites, and is not on top of a site or shown twice.");
    }

    private static LookCheck cyborgConstructExamine() {
        return LookCheck.of("cyborg-construct-examine", "Cyborg Construct: Examine the stored cards", "5_13")
                .why("You may look at your own stored cards at any time. Your opponent may see only card backs.")
                .playedBy(LIGHT)
                .light("construct", "5_13").light("lobot", "5_6").light("luke", "1_19").light("han", "1_11").light("leia", "1_17")
                .arrange(table -> {
                    table.at(table.lightStart(), "lobot");
                    table.attach("lobot", "construct");
                    table.stackFaceDown("construct", "luke", "leia");
                    table.hand("han");
                    table.force(LIGHT, 8);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Click Cyborg Construct (on Lobot), choose \"'Store' a card from hand\" and choose Han. Then right-click a face-down card there and choose \"Examine\".",
                        use(LIGHT, "construct", "'Store' a card from hand"))
                .shouldSee("Three cards lie face down with Cyborg Construct on Lobot.",
                        "Pointing at one of them, or right-click and \"Examine\", shows you its picture and its card information.",
                        "On the other side of the table (\"Sit on the other side\") you see three card backs, and right-click shows a card back too.");
    }

    private static LookCheck tightSqueeze() {
        return LookCheck.of("tight-squeeze", "Tight Squeeze during an Attack Run", "4_65", "2_42")
                .why("Starfighters fly down from the Death Star system into the Trench, and two of them are lost there.")
                .playedBy(LIGHT)
                .light("squeeze", "4_65").light("red2", "2_70").light("biggs", "1_3").light("torpedoes", "1_158")
                .light("deathStar", "7_117").light("trench", "2_62").light("attackRun", "2_42")
                .dark("tie1", "1_304").dark("tie2", "1_304").dark("tie3", "1_304")
                .arrange(table -> {
                    table.locations("deathStar", "trench");
                    table.attach("trench", "attackRun");
                    table.at("deathStar", "red2", "tie1", "tie2", "tie3");
                    table.pilot("red2", "biggs");
                    table.attach("red2", "torpedoes");
                    table.hand("squeeze");
                    table.force(LIGHT, 6);
                    table.skipTo(LIGHT, Phase.MOVE);
                })
                .step("Click Attack Run and choose \"Attempt to 'blow away' Death Star\" (your opponent follows with three TIEs by themselves).",
                        use(LIGHT, "attackRun", "Attempt to 'blow away'"),
                        pick(DARK, "", "tie1"),
                        pick(DARK, "", "tie2"),
                        pick(DARK, "", "tie3"))
                .step("Click Tight Squeeze in your hand.",
                        use(LIGHT, "squeeze", "Force opponent to forfeit two"))
                .step("Pass until the Attack Run is over (your opponent chooses two TIEs to forfeit by themselves).",
                        pick(DARK, "to forfeit", "tie1", "tie2"),
                        passUntil(LIGHT, LIGHT, Phase.MOVE))
                .shouldSee("After step 1: Red 2 and the three TIEs are at the Trench, on their own sides. Nothing of them is left at the Death Star system.",
                        "After step 3: two TIEs are in your opponent's Lost Pile. Red 2 and the last TIE are back at the Death Star system.",
                        "Biggs and the Proton Torpedoes are still on Red 2.");
    }

    private static LookCheck attackRun() {
        return LookCheck.of("attack-run", "Attack Run: the Death Star is blown away", "2_42", "7_117")
                .why("A system disappears with all its sites, the characters on them and a card between two of them.")
                .playedBy(LIGHT)
                .light("red2", "2_70").light("biggs", "1_3").light("torpedoes", "1_158")
                .light("deathStar", "7_117").light("trench", "2_62").light("attackRun", "2_42").light("accessDenied", "5_15")
                .light("firstDraw", "5_12").light("secondDraw", "4_71")
                .dark("corridor", "1_284").dark("warRoom", "1_287").dark("tarkin", "1_179")
                .arrange(table -> {
                    table.locations("deathStar", "trench", "corridor", "warRoom");
                    table.attach("trench", "attackRun");
                    table.at("deathStar", "red2");
                    table.pilot("red2", "biggs");
                    table.attach("red2", "torpedoes");
                    table.at("warRoom", "tarkin");
                    table.hand("accessDenied");
                    table.force(LIGHT, 8);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                    table.onTopOf(Zone.RESERVE_DECK, "firstDraw", "secondDraw");
                })
                .step("Deploy Access Denied between the Detention Block Corridor and the War Room.",
                        use(LIGHT, "accessDenied", "between"),
                        pick(LIGHT, "Choose", "corridor"),
                        pick(LIGHT, "Choose", "warRoom"))
                .step("Go to your move phase, click Attack Run and choose \"Attempt to 'blow away' Death Star\". Pass until it is over.",
                        passUntil(LIGHT, LIGHT, Phase.MOVE),
                        use(LIGHT, "attackRun", "Attempt to 'blow away'"),
                        passUntil(LIGHT, LIGHT, Phase.MOVE))
                .shouldSee("Before: the Death Star system, its Trench and two more Death Star sites stand on the table, with Tarkin at the War Room.",
                        "After step 2: the Death Star system lies face down, because it is blown away.",
                        "Its sites, Tarkin and Access Denied are gone, no gap is left in the row, and the other locations have not changed.");
    }

    private static LookCheck setYourCourse() {
        return LookCheck.of("set-your-course", "Set Your Course For Alderaan: Alderaan is blown away", "111_6", "2_130")
                .why("A system is blown away and turned over, and the Objective flips at the same moment.")
                .playedBy(DARK)
                .light("alderaan", "1_121")
                .dark("ignition", "2_130").dark("deathStar", "2_143").dark("laser", "2_161")
                .dark("corridor", "1_284").dark("bay", "1_285").dark("objective", "111_6").dark("draw", "5_128")
                .arrange(table -> {
                    table.locations("deathStar", "alderaan", "corridor", "bay");
                    table.objective("objective");
                    table.attach("deathStar", "laser");
                    table.orbit("deathStar", "Alderaan");
                    table.hand("ignition");
                    table.force(DARK, 8);
                    table.skipTo(DARK, Phase.CONTROL);
                    table.onTopOf(Zone.RESERVE_DECK, "draw");
                })
                .step("Click Commence Primary Ignition in your hand.",
                        use(DARK, "ignition", ""))
                .shouldSee("Before: the Death Star orbits Alderaan, with the Superlaser on it, and Set Your Course For Alderaan is on your side of the table.",
                        "After: Alderaan lies face down in its place, because it is blown away.",
                        "The Objective has turned over: it now shows The Ultimate Power In The Universe.",
                        "The Death Star, its Superlaser and its sites are still there.");
    }

    private static LookCheck landingClaw() {
        return LookCheck.of("landing-claw", "Landing Claw", "4_11")
                .why("Your starfighter hangs on an opponent's starship and travels with it.")
                .playedBy(LIGHT)
                .startingLocations("6_87", "1_282")
                .light("claw", "4_11").light("xwing", "1_146").light("luke", "1_19").light("roche", "7_124")
                .dark("destroyer", "1_302")
                .arrange(table -> {
                    table.locations("roche");
                    table.at(table.darkStart(), "xwing", "destroyer");
                    table.attach("xwing", "claw");
                    table.pilot("xwing", "luke");
                    table.force(DARK, 4);
                    table.force(LIGHT, 4);
                    table.skipTo(LIGHT, Phase.CONTROL);
                })
                .step("Click Landing Claw (on the X-wing), choose to attach, then choose the Star Destroyer.",
                        use(LIGHT, "claw", "Attach"),
                        pick(LIGHT, "", "destroyer"))
                .step("Pass until your opponent has moved in their move phase (the Star Destroyer moves by itself).",
                        passUntil(LIGHT, DARK, Phase.MOVE),
                        use(DARK, "destroyer", "Move"),
                        pick(DARK, "", "roche"),
                        passUntil(LIGHT, DARK, Phase.DRAW))
                .step("Click Landing Claw and choose to detach.",
                        use(LIGHT, "claw", "Detach"))
                .shouldSee("After step 1: the X-wing, with Luke and the claw on it, hangs on the Star Destroyer.",
                        "After step 2: both are at the Roche system.",
                        "After step 3: the X-wing is a card of its own again, on your side of Roche, with Luke and the claw still on it.");
    }

    private static LookCheck doubleAgent() {
        return LookCheck.of("double-agent", "Double Agent: the Tonnika Sisters change sides", "2_48", "1_195")
                .why("A character crosses over to the other player at the same site.")
                .playedBy(LIGHT)
                .light("agent", "2_48").light("luke", "1_19")
                .dark("sisters", "1_195").dark("trooper", "1_194")
                .arrange(table -> {
                    table.at(table.darkStart(), "sisters", "trooper", "luke");
                    table.hand("agent");
                    table.force(LIGHT, 4);
                    table.skipTo(LIGHT, Phase.CONTROL);
                })
                .step("Click Double Agent in your hand, choose to convert the Tonnika Sisters, then choose them.",
                        use(LIGHT, "agent", "Convert Tonnika Sisters"),
                        pick(LIGHT, "", "sisters"))
                .shouldSee("Before: the Tonnika Sisters stand with the stormtrooper on your opponent's side of the Marketplace.",
                        "After: they stand with Luke on your side, turned to face you like your other cards.",
                        "The power numbers at the site changed with them.");
    }

    private static LookCheck slipSlidingAway() {
        return LookCheck.of("slip-sliding-away", "Slip Sliding Away and two Weather Vanes", "5_154", "5_30", "5_127")
                .why("A character hangs on Weather Vane, off the table's locations, and is lost from there.")
                .playedBy(DARK)
                .light("vane", "5_30").light("luke", "1_19")
                .dark("sliding", "5_154").dark("darkVane", "5_127").dark("trooper", "1_194")
                .arrange(table -> {
                    table.sideOfTable("vane", "darkVane");
                    table.stack("vane", "luke");
                    table.stack("darkVane", "trooper");
                    table.hand("sliding");
                    table.force(DARK, 5);
                    table.skipTo(DARK, Phase.CONTROL);
                })
                .step("Click Slip Sliding Away in your hand, choose \"Make character ... lost\", then choose Luke.",
                        use(DARK, "sliding", "Make character"),
                        pick(DARK, "", "luke"))
                .shouldSee("Before: Luke is on your opponent's Weather Vane and the stormtrooper on yours, both face up.",
                        "Both Weather Vanes and both characters can be read, and it is clear who is on which.",
                        "After: Luke is in your opponent's Lost Pile, both Weather Vanes are still on the table, and the stormtrooper is still on yours.");
    }

    private static LookCheck securityTower() {
        return LookCheck.of("security-tower", "Security Tower: a captive goes to prison", "5_172")
                .why("A captive leaves his escort and is kept by the site itself, on nobody's side.")
                .playedBy(DARK)
                .light("han", "1_11").light("leia", "1_17")
                .dark("tower", "5_172").dark("boba", "5_91").dark("trooper", "1_194")
                .arrange(table -> {
                    table.locations("tower");
                    table.at("tower", "boba", "trooper", "han", "leia");
                    table.capture("han", "boba");
                    table.imprison("leia", "tower");
                    table.force(DARK, 5);
                    table.skipTo(DARK, Phase.MOVE);
                })
                .step("Click Boba Fett and choose to deliver Han to the prison.",
                        use(DARK, "boba", "eliver"))
                .shouldSee("Before: Leia is imprisoned at the Security Tower and Han is held by Boba Fett.",
                        "After: Han and Leia are both imprisoned at the Security Tower, and you can read both.",
                        "Neither of them looks like a free character on either side of the site.");
    }

    private static LookCheck carboniteCaptive() {
        return LookCheck.of("frozen-captive", "A frozen captive is left behind", "5_114")
                .why("A frozen captive may lie at a site without an escort.")
                .playedBy(DARK)
                .light("han", "1_11")
                .dark("boba", "5_91").dark("dining", "5_168")
                .arrange(table -> {
                    table.locations("dining");
                    table.at("dining", "boba", "han");
                    table.capture("han", "boba");
                    table.freeze("han");
                    table.force(DARK, 5);
                    table.skipTo(DARK, Phase.MOVE);
                })
                .step("Click Boba Fett, choose to leave the frozen captive unattended.",
                        use(DARK, "boba", "nattended"))
                .step("Move Boba Fett to the Chasm Walkway.",
                        use(DARK, "boba", "Move"),
                        pick(DARK, "", "light-start"))
                .shouldSee("Before: Han is on Boba Fett and shows that he is frozen.",
                        "After step 1: Han is a card of its own at the Dining Room and still shows that he is frozen.",
                        "After step 2: Boba Fett is at the Chasm Walkway and Han is still at the Dining Room.");
    }

    private static LookCheck convertedSite() {
        return LookCheck.of("converted-site", "A site is converted", "1_128", "1_290")
                .why("Your Cantina goes on top of your opponent's Cantina, with everybody standing there.")
                .playedBy(LIGHT)
                .light("cantina", "1_128").light("luke", "1_19")
                .dark("darkCantina", "1_290").dark("vader", "1_168").dark("trooper", "1_194")
                .arrange(table -> {
                    table.locations("darkCantina");
                    table.at("darkCantina", "vader", "trooper", "luke");
                    table.hand("cantina");
                    table.force(LIGHT, 5);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Deploy your Tatooine: Cantina from your hand.",
                        use(LIGHT, "cantina", "Deploy"))
                .shouldSee("After: your Cantina, with its own picture, is in the place of your opponent's, and only one Cantina can be seen.",
                        "Luke, Darth Vader and the stormtrooper are still there, each on his own side.");
    }

    private static LookCheck elisHelrot() {
        return LookCheck.of("elis-helrot", "Elis Helrot: a whole group moves at once", "1_243")
                .why("Several characters, one with a weapon on him, leave one site and appear at another.")
                .playedBy(DARK)
                .light("luke", "1_19")
                .dark("elis", "1_243").dark("vader", "1_168").dark("saber", "1_324").dark("tarkin", "1_179").dark("boba", "5_91").dark("draw", "1_194")
                .arrange(table -> {
                    table.at(table.darkStart(), "vader", "tarkin", "boba", "luke");
                    table.attach("vader", "saber");
                    table.hand("elis");
                    table.force(DARK, 10);
                    table.skipTo(DARK, Phase.CONTROL);
                    table.onTopOf(Zone.RESERVE_DECK, "draw");
                })
                .step("Click Elis Helrot in your hand, choose the Marketplace, then the Chasm Walkway, then Darth Vader and Tarkin. A destiny is drawn; say yes to using that much Force.",
                        use(DARK, "elis", "'Transport' characters"),
                        pick(DARK, "from", "dark-start"),
                        pick(DARK, " to", "light-start"),
                        pick(DARK, "Choose characters", "vader", "tarkin"),
                        choose(DARK, "Do you want to use", "Yes"))
                .shouldSee("After: Darth Vader, still with his lightsaber, and Tarkin are at the Chasm Walkway.",
                        "Boba Fett and Luke are still at the Marketplace, and nobody is shown at both sites.");
    }

    private static LookCheck undercoverSpy() {
        return LookCheck.of("undercover-spy", "An undercover spy breaks cover", "7_48")
                .why("Your spy stands on your opponent's side of the site until he breaks cover, then he crosses over.")
                .playedBy(LIGHT)
                .light("spy", "7_48").light("leia", "1_17")
                .dark("corridor", "1_284").dark("vader", "1_168").dark("trooper", "1_194")
                .arrange(table -> {
                    table.locations("corridor");
                    table.at("corridor", "vader", "trooper", "leia");
                    table.hand("spy");
                    table.force(LIGHT, 8);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Deploy TK-422 from your hand as an Undercover spy to the Detention Block Corridor.",
                        use(LIGHT, "spy", "Deploy"),
                        pick(LIGHT, "", "corridor"))
                .step("Pass until your move phase. Click TK-422 and choose \"'Break cover'\".",
                        passUntil(LIGHT, LIGHT, Phase.MOVE),
                        use(LIGHT, "spy", "reak cover"))
                .shouldSee("After step 1: TK-422 stands with Darth Vader and the stormtrooper on your opponent's side, the only Light Side card there.",
                        "The power numbers do not count him.",
                        "After step 2: he stands beside Leia on your side and his power counts for you.");
    }

    private static LookCheck speederBikeFollows() {
        return LookCheck.of("aratech-corporation", "Aratech Corporation: a speeder bike follows", "8_117")
                .why("In the middle of your opponent's move your speeder bike, with its rider, moves after them.")
                .playedBy(DARK)
                .light("luke", "1_19")
                .dark("aratech", "8_117").dark("carida", "8_156").dark("bike", "8_169").dark("scout", "8_92")
                .dark("dense", "8_162").dark("dark", "8_161")
                .arrange(table -> {
                    table.locations("carida", "dense", "dark");
                    table.attach("carida", "aratech");
                    table.at("dense", "bike", "luke");
                    table.pilot("bike", "scout");
                    table.force(LIGHT, 4);
                    table.skipTo(LIGHT, Phase.MOVE);
                })
                .step("Pass until your opponent has moved Luke. When you are asked, choose \"Have speeder bike follow\".",
                        use(LIGHT, "luke", "Move"),
                        pick(LIGHT, "", "dark"),
                        use(DARK, "aratech", "follow"),
                        pick(DARK, "", "bike"))
                .shouldSee("After: Luke and the speeder bike are both at the next Endor site, on their own sides.",
                        "The biker scout is still on the speeder bike, and nobody is left at the first site.");
    }

    private static LookCheck jediArchives() {
        return LookCheck.of("jedi-archives", "Coruscant: Jedi Archives goes beside the Council Chamber", "1250_71")
                .why("This site may stand only next to the Jedi Council Chamber.")
                .playedBy(LIGHT)
                .light("archives", "1250_71").light("council", "12_76").light("dock", "12_74").light("luke", "1_19")
                .arrange(table -> {
                    table.locations("council", "dock");
                    table.at("council", "luke");
                    table.hand("archives");
                    table.force(LIGHT, 4);
                    table.skipTo(LIGHT, Phase.DEPLOY);
                })
                .step("Deploy Jedi Archives from your hand, on the left of the Jedi Council Chamber.",
                        use(LIGHT, "archives", "Deploy"))
                .shouldSee("After: Jedi Archives stands right beside the Jedi Council Chamber, and the other Coruscant site is not between them.",
                        "Luke is still at the Jedi Council Chamber.");
    }
}
