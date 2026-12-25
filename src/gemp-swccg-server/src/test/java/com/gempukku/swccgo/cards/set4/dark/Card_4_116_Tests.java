package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_4_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_2");
                    put("bad", "1_91");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("card", "4_116");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BadFeelingHaveIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bad Feeling Have I", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BadFeelingHaveIDeploysOnOpponentsSideOfTableAndAddsTwoToDeployCostOfNamedCharacters() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable) {
                scn.MoveCardsToDSHand(scn.GetDSCard("card"));
                scn.EnsureDSForcePile(3);
                scn.SkipToPhase(Phase.DEPLOY);
                scn.DSDeployCard(scn.GetDSCard("card"));
                scn.PassAllResponses();
                assertEquals(scn.LS, scn.GetDSCard("card").getZoneOwner());
            }
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
            scn.EnsureLSForcePile(10);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("luke"), scn.GetLSStartingLocation());
            assertEquals(force - (onTable ? 5 : 3), scn.GetLSForcePileCount());
            scn.DSPass();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("rebel"), scn.GetLSStartingLocation());
            assertEquals(force - (onTable ? 5 : 3) - 1, scn.GetLSForcePileCount());
        }
    }

    @Test
    public void BadFeelingHaveIPreventsOpponentFromPlayingBadFeelingCards() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable)
                scn.MoveCardsToLSSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToLSHand(scn.GetLSCard("bad"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
            scn.PassForceUseResponses();
            if (scn.DSDecisionAvailable("BATTLE_INITIATED"))
                scn.DSPass();
            assertEquals(!onTable, scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("bad")));
        }
    }
}
