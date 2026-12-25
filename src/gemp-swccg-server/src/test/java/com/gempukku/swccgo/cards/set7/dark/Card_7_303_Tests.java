package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Death Star Assault Squadron */
public class Card_7_303_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "7_303"); // Death Star Assault Squadron
                    put("system", "1_282"); // Dantooine
                    put("vader", "1_168"); // Darth Vader
                    put("custom", "1_306"); // Vader's Custom TIE
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarAssaultSquadronStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Death Star Assault Squadron", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(12, card.getDeployCost(), scn.epsilon);
        assertEquals(10, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.SQUADRON, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void DeathStarAssaultSquadronPermanentPilotsProvideAbilityTenAndAddNineToPower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("card"));
        assertEquals(3 + 9, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(10, scn.GetDSAbilityAtLocation(scn.GetDSCard("system")));
    }

    @Test
    public void DeathStarAssaultSquadronKeepsVaderAndCustomTieFromDeployingWhileOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("custom"), scn.GetDSCard("tarkin"));
        scn.EnsureDSForcePile(8);
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("vader")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("custom")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("tarkin")));
    }
}
