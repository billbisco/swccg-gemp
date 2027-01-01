package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("target", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("card", "2_116");
                    put("star", "1_302");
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
    public void AstromechShortageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Astromech Shortage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AstromechShortageDeploysOnOpponentsSideOfTableForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetDSCard("card").getZoneOwner());
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    /** The Force used by the opponent to deploy the given card. */
    private int ForceUsed(String name, boolean onTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        if (onTable)
            scn.MoveCardsToLSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(name), scn.GetLSCard("tatooine"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void AstromechShortageAddsOneToDeployCostOfOpponentsStarshipsWithNavComputer() {
        assertEquals(2, ForceUsed("target", false));
        assertEquals(2 + 1, ForceUsed("target", true));
    }

    @Test
    public void AstromechShortageDoesNotAffectYourOwnStarships() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            if (onTable)
                scn.MoveCardsToLSSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToDSHand(scn.GetDSCard("star"));
            scn.EnsureDSForcePile(10);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard("star"), scn.GetLSCard("tatooine"));
            assertEquals(force - 8, scn.GetDSForcePileCount());
        }
    }
}
