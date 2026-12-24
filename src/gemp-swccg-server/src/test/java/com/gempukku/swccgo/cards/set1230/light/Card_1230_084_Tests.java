package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("attark", "1108_1");
                    put("crell", "6_2");
                    put("loje", "6_27");
                    put("vul", "6_45");
                    put("momaw", "1_20");
                    put("tzi", "2_22");
                    put("chadra", "6_9");
                    put("luke", "1_19");
                    put("table", "1230_84");
                }},
                new HashMap<>() {{
                    put("djas", "1_171");
                    put("trooper", "1_194");
                }},
                10, 10,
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
    public void BargainingTableStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("table").getBlueprint();
        assertEquals("Bargaining Table", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BargainingTableAddsToForfeitOfYourUniqueAliensOnly() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("table"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("attark"), scn.GetLSCard("crell"), scn.GetLSCard("tzi"),
                scn.GetLSCard("chadra"), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        // deploy 2, forfeit 3: +1
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("attark")));
        // deploy 2, forfeit 2 and deploy 3, forfeit 1: +2
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("crell")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("tzi")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("chadra")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("djas")));
    }

    @Test
    public void BargainingTableDeploysANamedAlienFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var table = scn.GetLSCard("table");
        var loje = scn.GetLSCard("loje");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(table);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("attark"), scn.GetLSCard("crell"), loje, scn.GetLSCard("vul"),
                scn.GetLSCard("momaw"), scn.GetLSCard("tzi"), scn.GetLSCard("chadra"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(table, "Deploy alien from Reserve Deck");
        for (String alien : new String[]{"attark", "crell", "loje", "vul", "momaw", "tzi"}) {
            assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard(alien)));
        }
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("chadra")));
        scn.LSChooseCard(loje);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), loje);
        if (scn.AwaitingDSDeployPhaseActions()) {
            scn.DSPass();
        }
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(table, "Deploy alien from Reserve Deck"));
    }

    @Test
    public void BargainingTableIsImmuneToAlter() {
        var scn = GetScenario();
        var table = scn.GetLSCard("table");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(table);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), table, Title.Alter));
    }
}
