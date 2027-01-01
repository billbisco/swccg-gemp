package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                put("combo", "227_26");
                put("luke", "1_19");
                    put("beskar", "220_6");
                    put("beskar2", "220_6");
                    put("falcon", "1_143");
                    put("system", "1_122");
                    put("cavern", "6_82");
                    put("trooper", "1_28");
            }},
            new HashMap<>() {{
                    put("vader", "1_168");
                    put("pass", "6_157");
            }},
            10,
            10,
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
    public void TheMandalorianAndGroguStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();
        
        assertEquals("The Mandalorian & Grogu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DIN);
            add(Persona.GROGU);
        }});
    }

    @Test
    public void TheMandalorianAndGroguCountsAsTheMandalorianAndGrogu() {
        //test1: printed title stays The Mandalorian & Grogu
        //test2: getTitles lists the two component titles
        //test3: title filter The Mandalorian accepts the combo
        //test4: title filter Grogu accepts the combo
        //test5: those title filters do not accept Luke
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();

        assertEquals("The Mandalorian & Grogu", combo.getTitle()); //test1
        assertEquals(List.of("The Mandalorian", "Grogu"), combo.getTitles()); //test2
        assertTrue(Filters.title("The Mandalorian").accepts(scn.game(), combo)); //test3
        assertTrue(Filters.title("Grogu").accepts(scn.game(), combo)); //test4
        assertFalse(Filters.title("The Mandalorian").accepts(scn.game(), luke)); //test5
        assertFalse(Filters.title("Grogu").accepts(scn.game(), luke)); //test5
    }

    @Test
    public void TheMandalorianAndGroguAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("combo"));
        assertEquals(falcon.getBlueprint().getPower() + 3, scn.GetPower(falcon), scn.epsilon);
    }

    @Test
    public void TheMandalorianAndGroguDrawsTwoBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        //test1: at a site his ability of 4 gives one draw, so this text provides two
        //test2: a Rebel Trooper alone there draws none

        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("combo"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount()); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSBattleDestinyCount()); //test2
    }

    @Test
    public void TheMandalorianAndGroguTakesBeskarDeflectionIntoHandOncePerGame() {
        var scn = GetScenario();
        //test1: only Beskar Deflection may be taken
        //test2: afterwards neither the search nor the retrieval is available

        var combo = scn.GetLSCard("combo");
        var beskar = scn.GetLSCard("beskar");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), combo);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("beskar2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(beskar);
        scn.LSUseCardAction(combo, "Take Beskar Deflection into hand");
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(beskar);
        scn.PassAllResponses();
        assertInHand(beskar);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(combo)); //test2
    }

    @Test
    public void TheMandalorianAndGroguMayRetrieveBeskarDeflectionInstead() {
        var scn = GetScenario();

        var combo = scn.GetLSCard("combo");
        var beskar = scn.GetLSCard("beskar");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), combo);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"), beskar);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(combo, "Retrieve Beskar Deflection");
        scn.PassAllResponses();
        scn.LSChooseCard(beskar);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, beskar);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(combo));
    }

    @Test
    public void TheMandalorianAndGroguIsImmuneToNoneShallPass() {
        //test1: a Rebel Trooper deployed to a Jabba's Palace site may be sent back
        //test2: The Mandalorian & Grogu may not
        var scn = GetScenario();
        DeployToJabbasPalace(scn, scn.GetLSCard("trooper"));
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("pass"))); //test1

        scn = GetScenario();
        DeployToJabbasPalace(scn, scn.GetLSCard("combo"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("pass"))); //test2
    }

    private void DeployToJabbasPalace(VirtualTableScenario scn, PhysicalCardImpl card) {
        var cavern = scn.GetLSCard("cavern");
        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToDSHand(scn.GetDSCard("pass"));
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(7);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSChooseCard(cavern);
        scn.PassForceUseResponses();
    }
}
