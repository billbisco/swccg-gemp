package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The ways a Vader chokes, other than Darth Vader, Dark Lord Of The Sith's own text (see
 * {@link Achievement_i_find_your_lack_of_faith_disturbing_Tests}):
 * <ul>
 *   <li>Physical Choke (1_264, Dark Lost Interrupt): "If a Dark Jedi is present at a battle you have just won, use 1
 *   Force to attempt to choke any opposing character present. Draw destiny. If destiny &gt; target's ability, target is
 *   lost." Darth Vader (1_168) is the Dark Jedi; for the near miss the Emperor (9_109) is.</li>
 *   <li>Vader (101_5, Premiere Introductory Two-Player Game, power 4): "If in a losing battle, draw destiny. If destiny
 *   &gt; 4, 'choke' (lose) one Imperial present (your choice)." He chokes one of his own.</li>
 *   <li>Apology Accepted (4_137, Dark Used Interrupt): "At the end of any battle phase, lose one of your Imperials of
 *   ability &lt; 6 who survived a battle you lost this turn. ..." With Dark's Vader on table, Vader chokes him.</li>
 * </ul>
 */
final class ChokeTable {
    private ChokeTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("trooper", "1_028");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("introVader", "101_5");
                    put("emperor", "9_109");
                    put("stormtrooper", "1_194");
                    put("choke", "1_264");
                    put("apology", "4_137");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Dark's {@code darkJedi} (Darth Vader or the Emperor) battles Light's Rebel Trooper (ability 1) at the
     * Marketplace and wins. Dark then plays Physical Choke on the trooper with {@code destiny} as the choke destiny.
     */
    static void physicalChoke(VirtualTableScenario scn, String darkJedi, int destiny) {
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetDSCard(darkJedi), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("choke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        scn.DSExpectDecision("Battle winner and loser determined");
        assertEquals(1, scn.GetAbility(trooper));
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("choke"), "Choke an opponent's character");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
    }

    /**
     * Light's Obi-Wan and Luke (power 8) battle the Introductory Vader (power 4) and the Stormtrooper (power 1) at the
     * Marketplace. Vader is in a losing battle and Dark draws {@code destiny} for his 'choke'.
     */
    static void lightBeatsIntroVader(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("introVader"), scn.GetDSCard("stormtrooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareDSDestiny(destiny);
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(8, scn.GetLSTotalPower());
        assertEquals(5, scn.GetDSTotalPower());
    }

    /** After {@link #lightBeatsIntroVader} with destiny &gt; 4: Dark 'chokes' the Stormtrooper. */
    static void introVaderChokesTheStormtrooper(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose card to be lost");
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
    }

    /**
     * Light's Obi-Wan and Luke (power 8) beat the Stormtrooper (power 1) at the Marketplace, with Dark's Darth Vader
     * {@code vaderOnTable} at Dark's other site or not on table at all. Dark forfeits nothing: it pays the battle
     * damage from its Reserve Deck. At the end of Light's battle phase Dark plays Apology Accepted and loses the
     * Stormtrooper.
     */
    static void apologyAccepted(VirtualTableScenario scn, boolean vaderOnTable) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("stormtrooper"));
        if (vaderOnTable)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("apology"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(5);
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(8, scn.GetLSTotalPower());
        assertEquals(1, scn.GetDSTotalPower());
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        // 8 against 1: Dark owes 7.
        assertEquals(7, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Battle action");
        scn.DSPass();
        scn.LSPass();
        scn.DSExpectDecision("End of Battle phase");
        scn.DSPlayCard(scn.GetDSCard("apology"));
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponsesUntil("Choose amount of Force to activate");
        scn.DSDecided(2);
        scn.PassAllResponses();
    }
}
