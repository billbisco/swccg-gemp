package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ultimatum", "1230_92");
                    put("chamber", "6_81");
                    put("luke", "1_19");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("barrier", "1_249");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ultimatum").getBlueprint();
        assertEquals("Luke's Ultimatum", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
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
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ultimatum");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        assertEquals("Luke's Ultimatum", card.getTitle());
        assertFalse(card.getBlueprint().hasVirtualSuffix());
    }

    private static final String FREE_US = "Free us or die";

    private VirtualTableScenario BattleAt(boolean jabbasPalace) {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var site = jabbasPalace ? chamber : scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ultimatum"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ultimatum"), FREE_US));
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    private boolean ImmuneToSense(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, Title.Sense);
    }

    @Test
    public void LukesUltimatumFreeUsOrDieAddsOneToYourDestinyDrawsUntilEndOfBattleOncePerTurn() {
        var scn = BattleAt(true);
        var ultimatum = scn.GetLSCard("ultimatum");
        var alter = scn.GetLSCard("alter");
        assertFalse(ImmuneToSense(scn, alter));
        scn.LSUseCardAction(ultimatum, FREE_US);
        scn.PassAllResponses();
        assertTrue(ImmuneToSense(scn, alter));
        assertFalse(ImmuneToSense(scn, scn.GetDSCard("barrier")));
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(ultimatum, FREE_US));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.SkipBattleDestinyDraws(true);
        assertEquals(3 + 1, scn.GetLSTotalDestiny());
        // Darth Vader's own +1; the Effect does not change the opponent's draws
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
        assertInZone(Zone.SIDE_OF_TABLE, ultimatum);
    }

    @Test
    public void LukesUltimatumDestinyDrawsAreUnchangedWithoutTheAction() {
        var scn = BattleAt(true);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.SkipBattleDestinyDraws(true);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void LukesUltimatumFreeUsOrDieNeedsBattleAtJabbasPalaceSite() {
        var scn = BattleAt(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ultimatum"), FREE_US));
    }

    private void PlaceOutOfPlay(VirtualTableScenario scn) {
        var ultimatum = scn.GetLSCard("ultimatum");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(ultimatum);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(ultimatum, "Place out of play");
        scn.PassAllResponsesUntil("Choose a player");
        assertInZone(Zone.OUT_OF_PLAY, ultimatum);
    }

    @Test
    public void LukesUltimatumPlacedOutOfPlayMakesYouActivateTwoForce() {
        var scn = GetScenario();
        PlaceOutOfPlay(scn);
        int own = scn.GetLSForcePileCount();
        int opponents = scn.GetDSForcePileCount();
        scn.LSChoose(VirtualTableScenario.LS);
        scn.PassAllResponses();
        assertEquals(own + 2, scn.GetLSForcePileCount());
        assertEquals(opponents, scn.GetDSForcePileCount());
    }

    @Test
    public void LukesUltimatumPlacedOutOfPlayMayMakeOpponentActivateTwoForce() {
        var scn = GetScenario();
        PlaceOutOfPlay(scn);
        int own = scn.GetLSForcePileCount();
        int opponents = scn.GetDSForcePileCount();
        scn.LSChoose(VirtualTableScenario.DS);
        scn.PassAllResponses();
        assertEquals(own, scn.GetLSForcePileCount());
        assertEquals(opponents + 2, scn.GetDSForcePileCount());
    }
}
