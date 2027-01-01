package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hug", "3_49");
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("boshek", "1_4");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("myo", "1_189");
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
    public void RugHugStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hug").getBlueprint();

        assertEquals("Rug Hug", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side battles Vader at the Marketplace, holding the Interrupt. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var hug = scn.GetLSCard("hug");
        var vader = scn.GetDSCard("vader");
        var myo = scn.GetDSCard("myo");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(hug);
        scn.MoveCardsToLocation(dsLocation, vader, myo);
        scn.MoveCardsToLocation(dsLocation, characters);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
    }

    @Test
    public void RugHugAddsTwoBattleDestinyWithLukeAndChewie() {
        var scn = GetScenario();
        var hug = scn.GetLSCard("hug");
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");

        scn.StartGame();
        Battle(scn, luke, chewie);
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(hug, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, hug);
    }

    @Test
    public void RugHugAddsFourToPowerWithRebelAndAlien() {
        var scn = GetScenario();
        var hug = scn.GetLSCard("hug");
        var boshek = scn.GetLSCard("boshek");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        Battle(scn, wedge, boshek);
        assertFalse(scn.LSCardPlayAvailable(hug, "Add two battle destiny"));
        int before = scn.GetLSTotalPower();
        int destiny = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(hug, "Add 4 to power");
        scn.PassAllResponses();
        assertEquals(before + 4, scn.GetLSTotalPower());
        assertEquals(destiny, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, hug);
    }

    @Test
    public void RugHugMayNotBePlayedWithTwoRebelsAgainstOpponentsAlien() {
        var scn = GetScenario();
        var hug = scn.GetLSCard("hug");
        var luke = scn.GetLSCard("luke");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        Battle(scn, luke, wedge);
        assertFalse(scn.LSCardPlayAvailable(hug));
    }
}
