package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1230_78");
                    put("wicket", "1230_83");
                    put("endor", "8_68");
                    put("forest", "8_72");
                    put("strangle", "6_76");
                    put("lost1", "1_19");
                    put("lost2", "1_28");
                    put("lost3", "1_146");
                    put("lost4", "1_152");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("vader", "1_168");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();
        assertEquals("Princess Leia Organa", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LEIA);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    /** Leia as Boba Fett's captive at Endor: Dense Forest with Wicket there. */
    private VirtualTableScenario captiveOfBoba(boolean strangleLost) {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetDSCard("boba"), scn.GetLSCard("wicket"), scn.GetLSCard("leia"));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("leia"));
        if (strangleLost) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"), scn.GetLSCard("lost3"), scn.GetLSCard("lost4"), scn.GetLSCard("strangle"));
        } else {
            scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
        }
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void PrincessLeiaOrganaDeploysFreeOnlyAsACaptiveOfJabbaOrABountyHunter() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("boba"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(leia);
        assertFalse(selectable(scn, scn.LS, scn.GetLSStartingLocation()));
        assertFalse(selectable(scn, scn.LS, scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        assertEquals(scn.GetDSCard("boba"), leia.getEscort());
    }

    @Test
    public void PrincessLeiaOrganaCannotDeployWithoutJabbaOrABountyHunter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("leia")));
    }

    private VirtualTableScenario released() {
        return released(false);
    }

    private VirtualTableScenario released(boolean escape) {
        var scn = captiveOfBoba(true);
        scn.LSUseCardAction(scn.GetLSCard("wicket"), "Release");
        scn.LSChooseCard(scn.GetLSCard("leia"));
        while (!scn.LSReleaseDecisionAvailable()) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        if (escape) scn.LSChooseEscape();
        else scn.LSChooseRally();
        return scn;
    }

    private boolean mayRetrieve(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.LSDecisionAvailable("response") && scn.LSActionAvailable("Retrieve three cards")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.LSDecisionAvailable("response") && scn.LSActionAvailable("Retrieve three cards");
    }

    @Test
    public void PrincessLeiaOrganaWhenReleasedHerEscortIsLostAndYouMayRetrieveThreeCardsExceptStrangle() {
        var scn = released();
        assertTrue(mayRetrieve(scn));
        scn.LSChooseAction("Retrieve three cards");
        scn.PassAllResponses();
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("lost1")));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("lost2")));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("lost3")));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("lost4")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("strangle")));
        for (String key : new String[]{"lost1", "lost2", "lost4"}) {
            scn.LSChooseCard(scn.GetLSCard(key));
            scn.PassAllResponses();
        }
        assertEquals(2, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSCard("forest"), scn.GetLSCard("leia"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("boba"));
    }

    @Test
    public void PrincessLeiaOrganaRetrievalMayBeDeclined() {
        var scn = released();
        assertTrue(mayRetrieve(scn));
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("boba"));
    }

    /** Strangle against Boba Fett (ability 3 + power 4) and his captive Leia (power 3), Vader there too. */
    private VirtualTableScenario strangles(int destiny) {
        var scn = captiveOfBoba(false);
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("strangle"));
        scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void PrincessLeiaOrganaStrangleMayTargetAnEscortWhoIsNotAloneAndItsDestinyIsPlusOne() {
        //destiny 4 + 1 + 3 is more than 7
        var scn = strangles(4);
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("boba")));
        //destiny 3 + 1 + 3 is not
        scn = strangles(3);
        assertAtLocation(scn.GetLSCard("forest"), scn.GetDSCard("boba"));
    }

    @Test
    public void PrincessLeiaOrganaReleasedToUsedPileAlsoMakesHerEscortLost() {
        var scn = released(true);
        assertTrue(mayRetrieve(scn));
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("leia")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("boba"));
    }
}
