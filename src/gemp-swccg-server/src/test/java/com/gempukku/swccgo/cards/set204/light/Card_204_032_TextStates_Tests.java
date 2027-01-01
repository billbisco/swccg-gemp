package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Old Allies / We Need Your Help (Virtual Set 4): 204_32o (29 June 2016), 204_32o1 (errata of 17 September 2019) and
 * 204_32o2 (errata of 6 December 2019, to 12 December 2022).
 */
public class Card_204_032_TextStates_Tests {
    private static String front(String notDeploy) {
        return "Deploy Jakku system and Niima Outpost Shipyard (with [Episode VII] Falcon there). May deploy Graveyard Of Giants. For remainder of game, you may not deploy " + notDeploy + " Jedi. Your Destiny is suspended. Opponent's [Reflections II] objective targets Rey instead of Luke. While Rey at a battleground site, Visage Of The Emperor is suspended. While this side up, once per turn, may [download] a Jakku location. Flip this card if you control Jakku system and occupy two Jakku battleground sites (or vice versa).";
    }

    private static String back(String except) {
        return "While this side up, once per turn, may [download] a Jakku location. Once during opponent's control phase, if you control two Jakku battlegrounds and are about to lose Force" + except + ", may reduce that Force loss to 1 (may not be further reduced). Once per battle involving your Resistance character, may subtract 2 from a just drawn destiny. While with Han, your [Episode VII] characters and [Episode VII] starships are defense value +2. Flip this card if you do not occupy two battlegrounds.";
    }

    private static VirtualTableScenario game(String id) {
        StartingSetup allies = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>(Map.of("allies", id, "jakku", "204_26", "niima", "204_27", "falcon", "206_8", "graveyard", "204_14"));
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSChooseCard(scn.GetLSCard("graveyard"));
            }
        };
        return start(new HashMap<>() {{
                    put("luke", "1_19");
                    put("harc", "7_20"); // Harc Seff
                    put("fleet", "9_2"); // Combined Fleet Action
                    put("tuanul", "204_31");
                    put("villager", "204_13");
                    put("villager2", "204_13");
                    put("poe", "204_8"); // Resistance character
                    put("finn", "204_6"); // Resistance character
                    put("corvette", "1_140");
                }}, Map.of("vader", "1_168", "tarkin", "1_179", "tie1", "106_13", "tie2", "1_302"), allies, StartingSetup.DefaultDSGroundLocation);
    }

    /** Light Side controls Jakku and two battleground sites there. */
    private static VirtualTableScenario flipped(String id) {
        var scn = game(id);
        scn.MoveLocationToTable(scn.GetLSCard("tuanul"));
        scn.MoveCardsToLocation(scn.GetLSCard("jakku"), scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("villager"));
        scn.MoveCardsToLocation(scn.GetLSCard("tuanul"), scn.GetLSCard("villager2"));
        stepUntil(scn, () -> scn.GetLSCard("allies").isFlipped());
        return scn;
    }

    @Test
    public void OldAlliesOlderTexts() {
        assertTextState("204_32o", front("Luke or"), "Printed", "2016-06-29", "2019-09-09");
        assertTextState("204_32o_BACK", back(""), "Printed", "2016-06-29", "2019-09-09");
        assertTextState("204_32o1", front("Harc Seff, Luke, or"), "PC-E1", "2019-09-09", "2019-12-08");
        assertTextState("204_32o1_BACK", back(""), "PC-E1", "2019-09-09", "2019-12-08");
        assertTextState("204_32o2", front("Harc Seff, Luke, or"), "PC-E3", "2019-12-08", "2022-12-12");
        assertTextState("204_32o2_BACK", back(" (except to a Force drain at a Jakku location)"), "PC-E3", "2019-12-08", "2022-12-12");
    }

    @Test
    public void OldAlliesOlderTextsAllowHarcSeffOrCombinedFleetAction() {
        for (String id : new String[]{"204_32o", "204_32o1", "204_32o2", "204_32"}) {
            var scn = game(id);
            scn.MoveCardsToLocation(scn.GetLSCard("jakku"), scn.GetLSCard("corvette")); // an Admiral's Order needs a starship at a system
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("harc"), scn.GetLSCard("fleet"));
            scn.LSActivateForceCheat(10);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertFalse(id, scn.LSDeployAvailable(scn.GetLSCard("luke")));
            assertEquals(id, id.equals("204_32o"), scn.LSDeployAvailable(scn.GetLSCard("harc")));
            assertEquals(id, !id.equals("204_32"), scn.LSDeployAvailable(scn.GetLSCard("fleet")));
        }
    }

    @Test
    public void WeNeedYourHelpBeforeDecember2019ReducesForceDrainsAtJakkuToo() {
        //a third Jakku battleground, drained by Dark Side for more than 1
        for (String id : new String[]{"204_32o", "204_32o1", "204_32o2", "204_32"}) {
            var scn = flipped(id);
            var graveyard = scn.GetLSCard("jakku");
            scn.MoveCardsToLSHand(scn.GetLSCard("corvette"));
            scn.MoveCardsToLocation(graveyard, scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
            scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.ForceDrainModifier(graveyard, 2, scn.DS));
            stepUntil(scn, scn::AwaitingDSControlPhaseActions);
            scn.DSForceDrainAt(graveyard);
            assertEquals(id, id.equals("204_32o") || id.equals("204_32o1"),
                    offeredBefore(scn, scn.LS, scn.GetLSCard("allies"), "Reduce Force loss to 1", () -> scn.AwaitingLSForceLossPayment() || scn.AwaitingLSControlPhaseActions()));
        }
    }

    @Test
    public void WeNeedYourHelpOlderTextsSubtractFromADestinyOncePerBattle() {
        //a second battle in the same turn: once per battle before 12 December 2022, once per turn since
        for (String id : new String[]{"204_32o", "204_32o1", "204_32o2", "204_32"}) {
            var scn = flipped(id);
            var allies = scn.GetLSCard("allies");
            scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("poe"), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(scn.GetLSCard("tuanul"), scn.GetLSCard("finn"), scn.GetDSCard("tarkin"));
            stepUntil(scn, scn::AwaitingDSControlPhaseActions);
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.PrepareDSDestiny(1);
            scn.DSInitiateBattle(scn.GetLSCard("niima"));
            assertTrue(id, offeredBefore(scn, scn.LS, allies, "Subtract 2 from destiny", scn::AwaitingDSBattlePhaseActions));
            scn.LSUseCardAction(allies, "Subtract 2 from destiny");
            assertFalse(id, offeredBefore(scn, scn.LS, allies, "Subtract 2 from destiny", scn::AwaitingDSBattlePhaseActions));
            scn.PrepareDSDestiny(1);
            scn.DSInitiateBattle(scn.GetLSCard("tuanul"));
            assertEquals(id, !id.equals("204_32"), offeredBefore(scn, scn.LS, allies, "Subtract 2 from destiny", scn::AwaitingDSBattlePhaseActions));
        }
    }
}
