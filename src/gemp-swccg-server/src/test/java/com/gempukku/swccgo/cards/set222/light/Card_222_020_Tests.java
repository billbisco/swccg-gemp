package com.gempukku.swccgo.cards.set222.light;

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

/** Echo Base Trooper */
public class Card_222_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "222_20"); // Echo Base Trooper
                    put("corridor", "3_58"); // Hoth: Echo Corridor
                    put("ridge", "3_62"); // North Ridge
                    put("pack", "3_29"); // Echo Trooper Backpack
                    put("backdoor", "8_69"); // Back Door
                    put("other", "3_7"); // Echo Base Trooper Officer
                }},
                new HashMap<>() {{
                    put("top", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EchoBaseTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Echo Base Trooper", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_22);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ECHO_BASE_TROOPER);
        }});
    }

    @Test
    public void EchoBaseTrooperIsPowerPlusOneOnHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("card"));
        assertEquals(2 + 1, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void EchoBaseTrooperOncePerTurnMayDeployCardWithEchoInTitleFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("pack"), scn.GetLSCard("corridor"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy card with 'Echo' in title");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("pack"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("pack")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy card with 'Echo' in title"));
    }

    private boolean MayReveal(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetLSCard("backdoor"));
        scn.MoveCardsToLocation(site.equals("marketplace") ? scn.GetDSStartingLocation() : scn.GetLSCard(site), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reveal top card");
    }

    @Test
    public void EchoBaseTrooperMayRevealTopCardOfEachReserveDeckOnlyOnHothOrPresentWithScompLink() {
        assertTrue(MayReveal("ridge"));
        assertTrue(MayReveal("backdoor"));
        assertFalse(MayReveal("marketplace"));
    }
}
