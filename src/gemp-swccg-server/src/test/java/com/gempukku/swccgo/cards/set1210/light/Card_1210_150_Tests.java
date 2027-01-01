package com.gempukku.swccgo.cards.set1210.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1210_150_Tests {
    protected VirtualTableScenario GetScenario() { return scenarioWithStartingInterrupt(StartingSetup.DeclineLSStartingInterrupt); }

    private VirtualTableScenario scenarioWithStartingInterrupt(StartingSetup lsStartingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tread", "1210_150");
                    put("ultimatum", "6_58");
                    put("klorslug", "1_53");
                    put("attached", "2_40");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                lsStartingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @org.junit.Test
    public void DontTreadOnMeHasTheLatestText() {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<String, String>() {{ put("latest", "1210_150"); }},
                new java.util.HashMap<String, String>() {{  }},
                10, 10,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var card = scn.GetLSCard("latest").getBlueprint();
        org.junit.Assert.assertEquals("USED: Use 1 Force to [download] an Effect that deploys for free on table (or your side of table) and is always immune to Alter. STARTING: When drawing your starting hand, draw up to 12 cards instead of 8. Place this Interrupt in Reserve Deck.",
                card.getGameText());
        org.junit.Assert.assertNull(card.getLegacyVersion());
    }

    @Test
    public void DontTreadOnMeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tread").getBlueprint();

        assertEquals("Don't Tread On Me", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DontTreadOnMeDeploysAnEffectFromReserveDeckForOneForce() {
        var scn = GetScenario();
        var tread = scn.GetLSCard("tread");
        var ultimatum = scn.GetLSCard("ultimatum");
        var klorslug = scn.GetLSCard("klorslug");
        var attached = scn.GetLSCard("attached");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveCardsToLSHand(tread);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(ultimatum, klorslug, attached, rebel);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(tread, "Deploy an Effect from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //only the Effect that is always immune to Alter and deploys on your side of table
        scn.LSChooseCard(ultimatum);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, ultimatum);
        assertInZone(Zone.USED_PILE, tread);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void DontTreadOnMeCannotBePlayedWithoutForce() {
        var scn = GetScenario();
        var tread = scn.GetLSCard("tread");
        var ultimatum = scn.GetLSCard("ultimatum");

        scn.StartGame();
        scn.MoveCardsToLSHand(tread);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(tread));
    }

    @Test
    public void DontTreadOnMeAsAStartingInterruptDrawsUpToTwelveCardsInsteadOfEightAndGoesToReserveDeck() {
        var scn = GetScenario();
        scn = scenarioWithStartingInterrupt(new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return new HashMap<>(); }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSChooseCard(scn.GetLSCard("tread"));
                for (int i = 0; i < 4; ++i) scn.LSChooseYes();
                scn.PassAllResponses();
            }
        });
        var tread = scn.GetLSCard("tread");
        scn.StartGame(false);
        assertEquals(12, scn.GetLSHandCount());
        assertEquals(8, scn.GetDSHandCount());
        assertFalse(tread.getZone() == Zone.LOST_PILE || tread.getZone() == Zone.USED_PILE || tread.getZone() == Zone.TOP_OF_USED_PILE);
    }
}
