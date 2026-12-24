package com.gempukku.swccgo.cards.set1110.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1110_010_Tests {
    //an Objective in the deck would have to start the game
    private static final StartingSetup RalltiirOperationsOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("ro", "7_300");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("ounee", "112_4");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("rebellion", "1110_10");
                    put("stormtrooper", "1_194");
                    put("ralltiir", "2_148");
                    put("forest", "7_284");
                    put("cantina", "1_290");
                    put("dstrooper", "1_170");
                    put("djas", "1_171");
                    put("inhand", "1_169");
                    put("lostchar", "1_172");
                    put("losteffect", "1_210");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                RalltiirOperationsOutsideDeck,
                VirtualTableScenario.Open
        );
    }

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void InsignificantRebellionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rebellion").getBlueprint();

        assertEquals("Insignificant Rebellion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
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
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void InsignificantRebellionResetsYourTroopersToPowerTwo() {
        var scn = GetScenario();
        var rebellion = scn.GetDSCard("rebellion");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(rebellion);
        scn.MoveCardsToLocation(site, stormtrooper);
        assertEquals(2, scn.GetPower(stormtrooper), scn.epsilon);
    }

    private VirtualTableScenario withRebellion() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rebellion"));
        return scn;
    }

    @Test
    public void InsignificantRebellionDeploysOnlyWithRalltiirOperationsOnTable() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable) {
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ro"));
            }
            scn.MoveCardsToDSHand(scn.GetDSCard("rebellion"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(onTable, scn.DSCardPlayAvailable(scn.GetDSCard("rebellion")));
        }
    }

    @Test
    public void InsignificantRebellionYourTroopersArePowerTwo() {
        var scn = withRebellion();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("stormtrooper"), scn.GetDSCard("dstrooper"), scn.GetDSCard("djas"), scn.GetLSCard("rebel"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("stormtrooper")));
        //test1: a Death Star Trooper away from the Death Star would be power 1
        assertEquals(2, scn.GetPower(scn.GetDSCard("dstrooper")));
        //test2: opponent's trooper
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel")));
    }

    @Test
    public void InsignificantRebellionCancelsOuneeTaWhenPlayed() {
        var scn = withRebellion();
        var ounee = scn.GetLSCard("ounee");
        scn.MoveCardsToLSHand(ounee);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSPlayCard(ounee);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, ounee);
    }

    @Test
    public void InsignificantRebellionCancelsOuneeTaOnTable() {
        var scn = GetScenario();
        var ounee = scn.GetLSCard("ounee");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(ounee);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ro"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rebellion"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("rebellion"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(ounee));
    }

    /** You deploy the named site with Ralltiir on table. */
    private VirtualTableScenario deploysSite(String key) {
        var scn = withRebellion();
        scn.MoveLocationToTable(scn.GetDSCard("ralltiir"));
        scn.MoveCardsToDSHand(scn.GetDSCard(key));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployLocation(scn.GetDSCard(key));
        return scn;
    }

    /** Passes responses until the Effect offers the action; false if it never does. */
    private boolean mayUse(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSActionAvailable(text)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSActionAvailable(text);
    }

    @Test
    public void InsignificantRebellionYouMayActivateThreeForceWhenYouDeployASiteToRalltiir() {
        var scn = deploysSite("forest");
        int before = scn.GetDSForcePileCount();
        assertTrue(mayUse(scn, "Activate 3 Force"));
        scn.DSUseCardAction(scn.GetDSCard("rebellion"), "Activate 3 Force");
        scn.PassAllResponses();
        assertEquals(before + 3, scn.GetDSForcePileCount());
    }

    @Test
    public void InsignificantRebellionActivationMayBeDeclined() {
        var scn = deploysSite("forest");
        int before = scn.GetDSForcePileCount();
        scn.PassAllResponses();
        assertEquals(before, scn.GetDSForcePileCount());
    }

    @Test
    public void InsignificantRebellionNoActivationForASiteElsewhere() {
        var scn = deploysSite("cantina");
        int before = scn.GetDSForcePileCount();
        assertFalse(mayUse(scn, "Activate 3 Force"));
        assertEquals(before, scn.GetDSForcePileCount());
    }

    @Test
    public void InsignificantRebellionExchangesACardOfTheSameTypeWhenYouDrawBattleDestiny() {
        var scn = withRebellion();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("djas"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.MoveCardsToDSHand(scn.GetDSCard("inhand"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lostchar"), scn.GetDSCard("losteffect"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        assertTrue(mayUse(scn, "Exchange a card"));
        scn.DSUseCardAction(scn.GetDSCard("rebellion"), "Exchange a card");
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("lostchar")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("losteffect")));
        scn.DSChooseCard(scn.GetDSCard("lostchar"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("lostchar"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("inhand")));
    }
}
