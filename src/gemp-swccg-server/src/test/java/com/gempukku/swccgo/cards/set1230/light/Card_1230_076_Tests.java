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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

public class Card_1230_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("masterLuke", "1230_76");
                    put("tessek", "6_44");
                    put("tube", "1_148");
                    put("xwing", "1_146");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("djas", "1_171");
                    put("djas2", "1_171");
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

    private static final String PLACE = "Place alien in Force Pile";

    /** Battle at your site with Luke and the named Dark cards, in the weapons segment. */
    private VirtualTableScenario inBattle(int yourForce, int theirForce, String... dark) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("masterLuke"));
        for (String key : dark) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(key));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(yourForce + 1);
        scn.DrainLSForcePileTo(yourForce + 1);
        scn.EnsureDSForcePile(theirForce);
        scn.DrainDSForcePileTo(theirForce);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    private void useOnDjas(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("masterLuke"), PLACE);
        scn.LSChooseCard(scn.GetDSCard("djas"));
        scn.PassAllResponsesUntil("use or lose 3 Force");
    }

    @Test
    public void MasterLukePlacesOpponentsAlienInTheirForcePileForTwoForce() {
        var scn = inBattle(2, 0, "djas", "trooper");
        useOnDjas(scn);
        assertEquals(0, scn.GetLSForcePileCount());
        //without 3 Force to use, opponent may only lose 3 Force
        assertFalse(scn.DSChoiceAvailable("Use 3 Force instead"));
        scn.DSChoose(PLACE);
        scn.PassAllResponses();
        assertTrue(scn.GetDSForcePile().contains(scn.GetDSCard("djas")));
    }

    @Test
    public void MasterLukeOpponentMayUseThreeForceInstead() {
        var scn = inBattle(2, 3, "djas", "trooper");
        useOnDjas(scn);
        scn.DSChoose("Use 3 Force instead");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("djas"));
    }

    @Test
    public void MasterLukeOpponentMayLoseThreeForceInstead() {
        var scn = inBattle(2, 3, "djas", "trooper");
        useOnDjas(scn);
        int before = scn.GetDSLostPileCount();
        scn.DSChoose("Lose 3 Force instead");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(before + 3, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("djas"));
    }

    @Test
    public void MasterLukeNeedsTwoForce() {
        var scn = inBattle(1, 0, "djas");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("masterLuke"), PLACE));
    }

    @Test
    public void MasterLukeCannotTargetJabbaOrANonAlien() {
        var scn = inBattle(2, 0, "jabba", "trooper");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("masterLuke"), PLACE));
    }

    @Test
    public void MasterLukeCannotTargetOpponentsRep() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.gameState().setRep(scn.DS, scn.GetDSCard("djas2"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("masterLuke"), scn.GetDSCard("djas"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("masterLuke"), PLACE));
    }

    @Test
    public void MasterLukeImmunityToAttritionIsHigherWithAnAlienLeader() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("masterLuke");
        var tube = scn.GetLSCard("tube");
        var site = scn.GetLSStartingLocation();
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, tube, scn.GetDSCard("djas"));
        //test1: with an alien who is no leader
        assertEquals(4, querying.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        //test2: an alien leader here is with Luke even when enclosed in a vehicle
        scn.BoardAsPassenger(tube, scn.GetLSCard("tessek"));
        assertEquals(7, querying.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
    }

    @Test
    public void MasterLukeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), xwing);
        int before = scn.GetPower(xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("masterLuke"));
        assertEquals(before + 2, scn.GetPower(xwing));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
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

    /** The Light Side initiates a battle with Luke against these Dark Side cards; the Force Piles hold these amounts. */
    private VirtualTableScenario Battle(int lsForce, int dsForce, String... opponents) {
        var scn = GetScenarioWithOtherCards();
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
}
