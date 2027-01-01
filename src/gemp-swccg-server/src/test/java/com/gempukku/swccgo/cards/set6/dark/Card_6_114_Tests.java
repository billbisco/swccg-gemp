package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Murttoc Yine */
public class Card_6_114_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "6_114");
                    put("audience", "6_162");
                    put("evazan", "1_172");
                    put("labria", "1_184");
                    put("tonnika", "1_195");
                    put("garindan", "1_177");
                    put("djas", "1_171");
                    put("agent", "9_102");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MurttocYineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Murttoc Yine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void MurttocYineTakesOtherAlienOfNamedKindIntoHandForThreeForceOncePerControlPhase() {
        //offered: a smuggler, an information broker, a thief and a spy; not an alien of no such kind nor an Imperial spy
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("evazan"), scn.GetDSCard("labria"), scn.GetDSCard("tonnika"), scn.GetDSCard("garindan"), scn.GetDSCard("djas"), scn.GetDSCard("agent"));
        scn.MoveLocationToTable(scn.GetDSCard("audience"));
        scn.MoveCardsToLocation(scn.GetDSCard("audience"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("evazan"), scn.GetDSCard("labria"), scn.GetDSCard("tonnika"), scn.GetDSCard("garindan"), scn.GetDSCard("djas"), scn.GetDSCard("agent"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("evazan"), scn.GetDSCard("labria"), scn.GetDSCard("tonnika"), scn.GetDSCard("garindan")));
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tonnika"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("tonnika"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void MurttocYineMustBeAtJabbasPalaceSiteYouControl() {
        //test1: contested; test2: a site that is not a Jabba's Palace site
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("audience"));
        scn.MoveCardsToLocation(scn.GetDSCard("audience"), scn.GetDSCard("card"), scn.GetLSCard("trooper"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test2
    }
}
