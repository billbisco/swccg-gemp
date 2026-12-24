package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("endor", "8_68");
                    put("team", "8_78");
                }},
                new HashMap<>() {{
                    put("shield", "1111_19");
                    put("endorD", "8_157");
                    put("motti", "1_164");
                    put("praji", "1_167");
                    put("tagge", "1_178");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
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
    public void EndorShieldStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();
        assertEquals("Endor Shield", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void EndorShieldSitsOnTableImmuneToAlter() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
        assertTrue(shield.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    private float OpponentsForceGenerationAtEndor(boolean shield, boolean strikeTeam) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endorD"));
        if (shield)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (strikeTeam)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("team"));
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS);
    }

    @Test
    public void EndorShieldStopsOpponentsForceGenerationAtEndorUnlessRebelStrikeTeamOnTable() {
        float normal = OpponentsForceGenerationAtEndor(false, false);
        // Endor has 2 [Light Side Force]
        assertEquals(normal - 2, OpponentsForceGenerationAtEndor(true, false), 0.001);
        assertEquals(OpponentsForceGenerationAtEndor(false, true), OpponentsForceGenerationAtEndor(true, true), 0.001);
    }

    @Test
    public void EndorShieldTakesAdmiralCommanderGeneralOrMoffTwicePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("motti"), scn.GetDSCard("praji"), scn.GetDSCard("tagge"), scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"));
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Take admiral");
        scn.PassAllResponses();
        for (String officer : new String[]{"motti", "praji", "tagge", "tarkin"})
            assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard(officer)));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("motti"));
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Take admiral");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("tarkin"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield")));
    }

    @Test
    public void EndorShieldRaisesYourConvertedEndorSystemToTheTop() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endorD"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(scn.GetLSCard("endor"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("endor"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("endorD"));
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("endor"));
    }
}
