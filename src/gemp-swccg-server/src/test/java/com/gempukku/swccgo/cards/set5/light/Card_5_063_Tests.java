package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("protector", "5_63");
                    put("leia", "1_17");
                    put("chewie", "2_3");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("wookiee", "3_127");
                    put("frustration", "4_142");
                }},
                20,
                20,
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
    public void ProtectorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("protector").getBlueprint();

        assertEquals("Protector", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ProtectorAddsTwoBattleDestinyWithLeiaAndChewieInBattle() {
        var scn = GetScenario();
        var protector = scn.GetLSCard("protector");
        var leia = scn.GetLSCard("leia");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, leia, chewie, vader);
        scn.MoveCardsToLSHand(protector);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(protector, "Add two");
        scn.PassAllResponses();
        assertEquals(destinies + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, protector);
    }

    @Test
    public void ProtectorMayNotAddBattleDestinyWithoutChewie() {
        var scn = GetScenario();
        var protector = scn.GetLSCard("protector");
        var leia = scn.GetLSCard("leia");
        var chewie = scn.GetLSCard("chewie");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, leia, rebel, vader);
        scn.MoveCardsToLSHand(protector, chewie);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertFalse(scn.LSCardPlayAvailable(protector));
    }

    @Test
    public void ProtectorSatisfiesAllBattleDamageAndAttritionByLosingChewieFromHand() {
        var scn = GetScenario();
        var protector = scn.GetLSCard("protector");
        var leia = scn.GetLSCard("leia");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, leia, vader);
        scn.MoveCardsToLSHand(protector, chewie);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(7);
        scn.SkipToDamageSegment(true);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertTrue(scn.GetUnpaidLSAttrition() > 0);
        scn.LSPlayCard(protector, "Cancel all");
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(chewie));
        assertAtLocation(lsSite, leia);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ProtectorCancelsIdJustAsSoonKissAWookiee() {
        var scn = GetScenario();
        var protector = scn.GetLSCard("protector");
        var rebel = scn.GetLSCard("rebel");
        var wookiee = scn.GetDSCard("wookiee");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(wookiee);
        scn.MoveCardsToLSHand(protector, rebel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(lsSite);
        scn.PassForceUseResponses();
        scn.PassResponses("Deploying");
        scn.LSPass();
        scn.DSPlayCard(wookiee);
        scn.PassForceUseResponses();
        scn.LSPlayCard(protector, "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(wookiee));
        assertTrue(scn.GetLSLostPile().contains(protector));
        assertAtLocation(lsSite, rebel);
    }

    @Test
    public void ProtectorCancelsFrustration() {
        var scn = GetScenario();
        var protector = scn.GetLSCard("protector");
        var rebel = scn.GetLSCard("rebel");
        var frustration = scn.GetDSCard("frustration");

        scn.StartGame();
        scn.MoveCardsToDSHand(frustration);
        scn.MoveCardsToLSHand(protector, rebel);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(frustration);
        scn.LSPlayCard(protector, "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(frustration));
        assertTrue(scn.GetLSLostPile().contains(protector));
    }
}
