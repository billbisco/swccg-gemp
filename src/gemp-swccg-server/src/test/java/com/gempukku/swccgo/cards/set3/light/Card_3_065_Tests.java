package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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
import static org.junit.Assert.assertTrue;

public class Card_3_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("transport", "3_65");
                    put("corvette", "1_140");
                    put("bay", "1_129");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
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
    public void MediumTransportStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("transport").getBlueprint();

        assertEquals("Medium Transport", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MEDIUM_TRANSPORT);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TRANSPORT);
        }});
    }

    @Test
    public void MediumTransportDeploysToDockingBayLikeStarfighter() {
        for (String ship : new String[]{"transport", "corvette"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveLocationToTable(scn.GetLSCard("bay"));
            scn.MoveCardsToLSHand(scn.GetLSCard(ship));
            scn.EnsureLSForcePile(8);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard(ship));
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("tatooine")));
            assertEquals(ship.equals("transport"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("bay")));
        }
    }

    @Test
    public void MediumTransportLandsLikeStarfighter() {
        for (String ship : new String[]{"transport", "corvette"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveLocationToTable(scn.GetLSCard("bay"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(ship));
            scn.EnsureLSForcePile(3);
            scn.SkipToLSTurn(Phase.MOVE);
            assertEquals(ship.equals("transport"), scn.LSCardActionAvailable(scn.GetLSCard(ship), "Land"));
        }
    }

    @Test
    public void MediumTransportPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("transport"));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
        assertEquals(4, scn.GetPassengerCapacity(scn.GetLSCard("transport")));
    }
}
