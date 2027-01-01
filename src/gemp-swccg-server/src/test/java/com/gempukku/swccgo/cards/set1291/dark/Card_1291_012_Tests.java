package com.gempukku.swccgo.cards.set1291.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ominous Rumors (1291_12): the current (Legacy) card. */
public class Card_1291_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("rebel", "1_28");
                    put("leia", "1_17");
                    put("ls1", "8_72");
                }},
                new HashMap<>() {{
                    put("rumors", "1291_12");
                    put("bunker", "8_160");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("bike", "8_169");
                    put("grond", "8_102");
                    put("trooper", "8_92");
                    put("fenson", "8_108");
                    put("dyer", "8_93");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Virtual Block 9.1 sheet text (2014-01-10), the latest and only published version; GEMP showed an unpublished wording ('at least three'). Same play. */
    @Test
    public void OminousRumorsCurrentCardIsTheLatestText() {
        assertCurrentCard("1291_12", "Ominous Rumors",
                "Deploy on Bunker. Your scouts aboard speeder bikes are defense value = 5 and immune to Clash Of Sabers. Once per turn, if you control Bunker, may deploy an [Endor] Imperial here (except Fenson or Grond) or a forest from Reserve Deck; reshuffle. Canceled if opponent controls three Endor sites. (Immune to Alter.)");
    }

    @Test
    public void OminousRumorsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rumors").getBlueprint();

        assertEquals("Ominous Rumors", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_9);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void rumorsOnBunker(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
    }

    private int defense(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Math.round(scn.game().getModifiersQuerying().getDefenseValue(scn.gameState(), card));
    }


    @Test
    public void OminousRumorsDeploysOnlyOnBunker() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        var bunker = scn.GetDSCard("bunker");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToDSHand(rumors);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(rumors);
        assertTrue(scn.DSHasCardChoiceAvailable(bunker));
        assertFalse(scn.DSHasCardChoiceAvailable(dark));
        scn.DSChooseCard(bunker);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bunker, rumors));
    }

    @Test
    public void OminousRumorsMakesYourScoutsAboardSpeederBikesDefenseValueFive() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var trooper = scn.GetDSCard("trooper");
        var dark = scn.GetDSCard("dark");
        var dyer = scn.GetDSCard("dyer");
        rumorsOnBunker(scn);
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, bike, trooper);
        assertEquals(1, defense(scn, trooper));
        scn.BoardAsPilot(bike, trooper);
        assertEquals(5, defense(scn, trooper));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), trooper, Title.Clash_Of_Sabers));
    }

    @Test
    public void OminousRumorsDeploysAnEndorImperialToBunkerOncePerTurnWhileYouControlIt() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        var bunker = scn.GetDSCard("bunker");
        var dyer = scn.GetDSCard("dyer");
        var grond = scn.GetDSCard("grond");
        var fenson = scn.GetDSCard("fenson");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        rumorsOnBunker(scn);
        scn.MoveCardsToLocation(bunker, vader);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(dyer, grond, fenson, stormtrooper);
        scn.DSUseCardAction(rumors, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(4, scn.DSGetSelectableCount()); //Colonel Dyer, Biker Scout Trooper and two forests; not Grond, Fenson or the Stormtrooper
        scn.DSChooseCard(dyer);
        scn.PassAllResponses();
        assertAtLocation(bunker, dyer);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(rumors));
    }

    @Test
    public void OminousRumorsDeploysAForest() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        var bunker = scn.GetDSCard("bunker");
        var dark = scn.GetDSCard("dark");
        var vader = scn.GetDSCard("vader");
        rumorsOnBunker(scn);
        scn.MoveCardsToLocation(bunker, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(dark);
        scn.DSUseCardAction(rumors, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(dark);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, dark);
    }

    @Test
    public void OminousRumorsDeploysNothingWhileYouDoNotControlBunker() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        rumorsOnBunker(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(rumors));
    }

    @Test
    public void OminousRumorsIsCanceledWhenOpponentControlsThreeEndorSites() {
        var scn = GetScenario();
        var rumors = scn.GetDSCard("rumors");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var ls1 = scn.GetLSCard("ls1");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        var leia = scn.GetLSCard("leia");
        rumorsOnBunker(scn);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(ls1);
        scn.MoveCardsToLocation(dark, han);
        scn.MoveCardsToLocation(ancient, rebel);
        scn.MoveCardsToLSHand(leia);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), rumors)); //two sites
        scn.LSDeployCardAndPassResponses(leia, ls1);
        assertInZone(Zone.LOST_PILE, rumors);
    }
}
