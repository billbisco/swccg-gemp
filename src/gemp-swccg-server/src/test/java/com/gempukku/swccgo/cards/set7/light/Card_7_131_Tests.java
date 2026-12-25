package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_131_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("palace", "7_131");
                    put("alien", "6_9");
                    put("rebel", "1_28");
                    put("boShuda", "6_54");
                    put("chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("dsChamber", "6_162");
                    put("cavern", "6_165");
                    put("trooper", "1_194");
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
    public void JabbasPalaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("palace").getBlueprint();

        assertEquals("Tatooine: Jabba's Palace", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("palace")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("palace")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
    }

    @Test
    public void JabbasPalaceMakesDarkSideLoseOneForceForEachOfItsJabbasPalaceSitesItDoesNotOccupy() {
        var scn = GetScenario();
        var palace = scn.GetLSCard("palace");
        var dsChamber = scn.GetDSCard("dsChamber");
        var cavern = scn.GetDSCard("cavern");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(dsChamber);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, trooper);
        scn.MoveCardsToLSHand(palace);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(palace);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void JabbasPalaceKeepsBoShudaFromBeingCanceledWhileLightSideOccupiesWithAnAlien() {
        var scn = GetScenario();
        var palace = scn.GetLSCard("palace");
        var alien = scn.GetLSCard("alien");
        var rebel = scn.GetLSCard("rebel");
        var boShuda = scn.GetLSCard("boShuda");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(palace);
        scn.AttachCardsTo(chamber, boShuda);
        scn.MoveCardsToLocation(palace, rebel);
        assertFalse(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), boShuda));
        scn.MoveCardsToLocation(palace, alien);
        assertTrue(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.gameState(), boShuda));
    }
}
