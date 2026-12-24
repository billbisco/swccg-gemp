package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("debnoli", "7_14");
                    put("blaster", "1_152");
                    put("snowspeeder", "3_69");
                    put("xwing", "2_71");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("system", "1_288");
                    put("vader", "1_168");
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
    public void DebnoliStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("debnoli").getBlueprint();

        assertEquals("Debnoli", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void DebnoliAddsTwoToPowerOfVehicleHePilots() {
        var scn = GetScenario();
        var debnoli = scn.GetLSCard("debnoli");
        var snowspeeder = scn.GetLSCard("snowspeeder");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), snowspeeder);
        scn.BoardAsPilot(snowspeeder, debnoli);
        assertEquals(snowspeeder.getBlueprint().getPower().intValue() + 2, scn.GetPower(snowspeeder));
    }

    @Test
    public void DebnoliAddsTwoToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        var debnoli = scn.GetLSCard("debnoli");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetDSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, xwing);
        scn.BoardAsPilot(xwing, debnoli);
        assertEquals(xwing.getBlueprint().getPower().intValue() + 2, scn.GetPower(xwing));
    }

    /** Debnoli, armed with a blaster, fires at Vader (defense value 6) and draws the given destiny. */
    private void FireBlasterAtVader(VirtualTableScenario scn, String shooter, int destiny) {
        var site = scn.GetDSStartingLocation();
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), blaster);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
    }

    @Test
    public void DebnoliAddsOneToWeaponDestinyAndMakesCharactersHeHitsForfeitZero() {
        var scn = GetScenario();
        //test1: 6 + 1 > 6, so Vader is hit
        //test2: his forfeit is 0
        var vader = scn.GetDSCard("vader");

        FireBlasterAtVader(scn, "debnoli", 6);
        assertTrue(vader.isHit()); //test1
        assertEquals(0, scn.GetForfeit(vader)); //test2
    }

    @Test
    public void DebnoliAddsOnlyOneToWeaponDestiny() {
        var scn = GetScenario();
        //test1: 5 + 1 is not more than 6
        var vader = scn.GetDSCard("vader");

        FireBlasterAtVader(scn, "debnoli", 5);
        assertFalse(vader.isHit()); //test1
        assertEquals(8, scn.GetForfeit(vader));
    }

    @Test
    public void DebnoliDoesNotAddToWeaponDestinyOfAnotherCharacter() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireBlasterAtVader(scn, "chewie", 6);
        assertFalse(vader.isHit());
    }

    @Test
    public void DebnoliImmunityToAttritionIsLessThanTwoOrLessThanFiveWhileArmedWithBlaster() {
        var scn = GetScenario();
        //test1: unarmed
        //test2: armed with a blaster
        var debnoli = scn.GetLSCard("debnoli");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), debnoli);
        assertEquals(2, ImmuneToAttritionLessThan(scn, debnoli), scn.epsilon); //test1
        scn.AttachCardsTo(debnoli, blaster);
        assertEquals(5, ImmuneToAttritionLessThan(scn, debnoli), scn.epsilon); //test2
    }
}
