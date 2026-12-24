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

public class Card_8_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("initiative", "8_61");
                    put("greeve", "8_18");
                    put("cracken", "9_8");
                    put("trooper1", "8_10");
                    put("trooper2", "8_10");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("trooper3", "8_10");
                    put("trooper4", "8_10");
                }},
                new HashMap<>() {{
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
    public void TakeTheInitiativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("initiative").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side battles Vader at the Marketplace with these characters and holds the card. */
    private void LSBattlesVader(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var initiative = scn.GetLSCard("initiative");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(initiative);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLocation(site, characters);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void TakeTheInitiativeAddsOneToTotalBattleDestinyForEachScoutAndSpyInBattle() {
        var scn = GetScenario();
        //test1: Greeve and Cracken (scouts) and Leia (spy) add 3 to a destiny of 2
        var initiative = scn.GetLSCard("initiative");
        var greeve = scn.GetLSCard("greeve");
        var cracken = scn.GetLSCard("cracken");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        LSBattlesVader(scn, greeve, cracken, leia);
        scn.LSPlayUsedInterrupt(initiative);
        scn.PassAllResponsesUntil("weapons segment");
        scn.PrepareLSDestiny(2);
        scn.SkipToDamageSegment(true);
        assertEquals(2 + 3, scn.GetLSTotalDestiny()); //test1
        assertInZone(Zone.USED_PILE, initiative);
    }

    @Test
    public void TakeTheInitiativeAddsNoMoreThanSix() {
        var scn = GetScenario();
        //test1: seven of them
        var initiative = scn.GetLSCard("initiative");
        var greeve = scn.GetLSCard("greeve");
        var cracken = scn.GetLSCard("cracken");
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var leia = scn.GetLSCard("leia");
        var trooper3 = scn.GetLSCard("trooper3");
        var trooper4 = scn.GetLSCard("trooper4");

        scn.StartGame();
        LSBattlesVader(scn, greeve, cracken, leia, trooper1, trooper2, trooper3, trooper4);
        scn.LSPlayUsedInterrupt(initiative);
        scn.PassAllResponsesUntil("weapons segment");
        scn.PrepareLSDestiny(2);
        scn.SkipToDamageSegment(true);
        assertEquals(2 + 6, scn.GetLSTotalDestiny()); //test1
    }

    @Test
    public void TakeTheInitiativeCannotAddToBattleDestinyIfAnotherCharacterProvidesAbility() {
        var scn = GetScenario();
        var initiative = scn.GetLSCard("initiative");
        var greeve = scn.GetLSCard("greeve");
        var cracken = scn.GetLSCard("cracken");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        LSBattlesVader(scn, greeve, cracken, leia, luke);
        assertFalse(scn.LSPlayUsedInterruptAvailable(initiative));
        assertTrue(scn.LSPlayLostInterruptAvailable(initiative));
    }

    @Test
    public void TakeTheInitiativeAddsOneToPowerOfYourUniqueScoutsAndSpiesForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: Greeve and Leia, wherever they are
        //test2: not Luke or a non-unique scout
        //test3: until the end of the turn
        var initiative = scn.GetLSCard("initiative");
        var greeve = scn.GetLSCard("greeve");
        var trooper1 = scn.GetLSCard("trooper1");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(initiative);
        scn.MoveCardsToLocation(site, greeve, trooper1);
        scn.MoveCardsToLocation(chasm, leia, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int greevePower = scn.GetPower(greeve);
        int trooperPower = scn.GetPower(trooper1);
        scn.LSPlayLostInterrupt(initiative);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, initiative);
        assertEquals(greevePower + 1, scn.GetPower(greeve)); //test1
        assertEquals(3 + 1, scn.GetPower(leia));
        assertEquals(trooperPower, scn.GetPower(trooper1)); //test2
        assertEquals(3, scn.GetPower(luke));
        scn.SkipToDSTurn();
        assertEquals(greevePower, scn.GetPower(greeve)); //test3
        assertEquals(3, scn.GetPower(leia));
    }
}
