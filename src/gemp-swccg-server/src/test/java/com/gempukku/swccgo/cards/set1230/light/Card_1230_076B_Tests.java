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
import com.gempukku.swccgo.logic.modifiers.querying.Battle;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_076B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("masterLuke", "1230_76");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("alien", "1_196");
                    put("rep", "6_113");
                    put("repCopy", "6_113");
                    put("jabba", "6_109");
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
        var card = scn.GetLSCard("masterLuke").getBlueprint();
        assertEquals("Master Luke", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("masterLuke");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    /** The Light Side initiates a battle with Luke against these Dark Side cards; the Force Piles hold these amounts. */
    private VirtualTableScenario Battle(int lsForce, int dsForce, String... opponents) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("masterLuke"));
        for (String opponent : opponents) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(opponent));
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseForceCheat(scn.GetLSForcePileCount());
        scn.LSActivateForceCheat(lsForce + 1);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        scn.DSActivateForceCheat(dsForce);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    private void UseLuke(VirtualTableScenario scn) {
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.LSUseCardAction(scn.GetLSCard("masterLuke"), "Place alien");
        scn.LSChooseCard(scn.GetDSCard("alien"));
        scn.PassAllResponsesUntil("Opponent may use or lose");
    }

    @Test
    public void MasterLukeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), xwing);
        int power = scn.GetPower(xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("masterLuke"));
        assertEquals(power + 2, scn.GetPower(xwing));
    }

    @Test
    public void MasterLukePlacesAlienInOwnersForcePileOncePerBattle() {
        var scn = Battle(4, 3, "alien", "trooper");
        var alien = scn.GetDSCard("alien");
        UseLuke(scn);
        assertEquals(2, scn.GetLSForcePileCount());
        scn.DSChoose("Place alien");
        scn.PassAllResponses();
        assertInZone(Zone.FORCE_PILE, alien);
        assertEquals(alien, scn.GetTopOfDSForcePile());
        assertEquals(4, scn.GetDSForcePileCount());
    }

    @Test
    public void MasterLukeOpponentMayUseThreeForceInstead() {
        var scn = Battle(4, 3, "alien");
        UseLuke(scn);
        scn.DSChoose("Use 3 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("alien"));
        // The alien is still there, but this is once per battle
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("masterLuke")));
    }

    @Test
    public void MasterLukeOpponentMayLoseThreeForceInstead() {
        var scn = Battle(4, 2, "alien");
        int lost = scn.GetDSLostPileCount();
        UseLuke(scn);
        assertFalse(scn.DSChoiceAvailable("Use 3 Force"));
        scn.DSChoose("Lose 3 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 3, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("alien"));
    }

    @Test
    public void MasterLukeCostsTwoForce() {
        var scn = Battle(1, 3, "alien");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("masterLuke")));
    }

    @Test
    public void MasterLukeMayNotTargetJabbaOrNonAliens() {
        var scn = Battle(4, 3, "jabba", "trooper");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("masterLuke")));
    }

    @Test
    public void MasterLukeMayNotTargetARep() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("masterLuke");
        scn.StartGame();
        // The opponent's Rep card is not on table; another copy of it is
        scn.gameState().setRep(VirtualTableScenario.DS, scn.GetDSCard("rep"));
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("repCopy"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(luke));
    }

    @Test
    public void MasterLukeImmuneToAttritionLessThanFourOrSevenWithAlienLeader() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("masterLuke");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("alien"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"));
        assertEquals(7, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
    }
}
