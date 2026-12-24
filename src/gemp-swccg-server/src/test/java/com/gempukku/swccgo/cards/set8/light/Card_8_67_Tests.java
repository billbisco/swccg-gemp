package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_67_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chandrila", "8_67");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("mothma", "8_22");
                    put("city", "7_125");
                }},
                new HashMap<>() {{
                    put("destroyer1", "1_302");
                    put("destroyer2", "2_155");
                    put("tie", "1_304");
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
    public void ChandrilaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chandrila").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Generation(VirtualTableScenario scn, String player) {
        var chandrila = scn.GetLSCard("chandrila");
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), chandrila, player);
    }

    @Test
    public void ChandrilaAddsTwoToYourForceGenerationIfYouOccupyWithCapitalStarship() {
        var scn = GetScenario();
        //test1: not with a starfighter
        //test2: with a capital starship, even if you only occupy
        var chandrila = scn.GetLSCard("chandrila");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(chandrila);
        scn.MoveCardsToLocation(chandrila, xwing, tie);
        assertEquals(2, Generation(scn, scn.LS), scn.epsilon); //test1
        scn.MoveCardsToLocation(chandrila, corvette);
        assertEquals(2 + 2, Generation(scn, scn.LS), scn.epsilon); //test2
        assertEquals(1, Generation(scn, scn.DS), scn.epsilon);
    }

    @Test
    public void ChandrilaDoesNotAddToOpponentsForceGenerationForTheirCapitalStarship() {
        var scn = GetScenario();
        var chandrila = scn.GetLSCard("chandrila");
        var destroyer1 = scn.GetDSCard("destroyer1");

        scn.StartGame();
        scn.MoveLocationToTable(chandrila);
        scn.MoveCardsToLocation(chandrila, destroyer1);
        assertEquals(1, Generation(scn, scn.DS), scn.epsilon);
        assertEquals(2, Generation(scn, scn.LS), scn.epsilon);
    }

    private void CheckDSForceDrain(VirtualTableScenario scn, int amount) {
        var chandrila = scn.GetLSCard("chandrila");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(chandrila);
        scn.PassForceDrainStartResponses();
        assertEquals(amount, scn.GetForceDrainTotal());
    }

    @Test
    public void ChandrilaAddsOneToOpponentsForceDrainIfTheyControlWithTwoStarDestroyers() {
        var scn = GetScenario();
        var chandrila = scn.GetLSCard("chandrila");
        var destroyer1 = scn.GetDSCard("destroyer1");
        var destroyer2 = scn.GetDSCard("destroyer2");

        scn.StartGame();
        scn.MoveLocationToTable(chandrila);
        scn.MoveCardsToLocation(chandrila, destroyer1, destroyer2);
        CheckDSForceDrain(scn, 2 + 1);
    }

    @Test
    public void ChandrilaDoesNotChangeOpponentsForceDrainWithOneStarDestroyer() {
        var scn = GetScenario();
        var chandrila = scn.GetLSCard("chandrila");
        var destroyer1 = scn.GetDSCard("destroyer1");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(chandrila);
        scn.MoveCardsToLocation(chandrila, destroyer1, tie);
        CheckDSForceDrain(scn, 2);
    }

    @Test
    public void ChandrilaSubtractsOneFromOpponentsForceDrainWithNoCapitalStarship() {
        var scn = GetScenario();
        var chandrila = scn.GetLSCard("chandrila");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(chandrila);
        scn.MoveCardsToLocation(chandrila, tie);
        CheckDSForceDrain(scn, 2 - 1);
    }

    private void CheckMonMothmaDeployCost(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var chandrila = scn.GetLSCard("chandrila");
        var mothma = scn.GetLSCard("mothma");
        var city = scn.GetLSCard("city");
        scn.MoveLocationToTable(chandrila);
        scn.MoveLocationToTable(city, scn.gameState().getLocationPlacement(scn.game(), city, Title.Chandrila, null).getFirst());
        scn.MoveCardsToLSHand(mothma);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mothma);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, mothma);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void ChandrilaMakesMonMothmaDeployMinusTwoAtChandrilaLocation() {
        var scn = GetScenario();
        var city = scn.GetLSCard("city");

        scn.StartGame();
        CheckMonMothmaDeployCost(scn, city, 5 - 2);
    }

    @Test
    public void ChandrilaDoesNotChangeMonMothmasDeployCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        CheckMonMothmaDeployCost(scn, scn.GetLSStartingLocation(), 5);
    }

    @Test
    public void ChandrilaHasTwoLightAndOneDarkForceIcon() {
        var scn = GetScenario();
        var chandrila = scn.GetLSCard("chandrila");

        scn.StartGame();
        scn.MoveLocationToTable(chandrila);
        assertEquals(2, scn.GetLSIconsOnLocation(chandrila));
        assertEquals(1, scn.GetDSIconsOnLocation(chandrila));
    }
}
