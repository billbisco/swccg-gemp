package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sneak Attack */
public class Card_8_153_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "8_153"); // Sneak Attack
                    put("irol", "8_113"); // Sergeant Irol
                    put("biker", "8_92"); // Biker Scout Trooper
                    put("grond", "8_102"); // Lieutenant Grond
                    put("vader", "1_168"); // Darth Vader
                    put("drelosyn", "8_97"); // Corporal Drelosyn
                    put("misik", "8_98"); // Corporal Misik
                    put("oberk", "8_99"); // Corporal Oberk
                    put("b2", "8_92"); // Biker Scout Trooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SneakAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sneak Attack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** These Dark Side characters battle Han at your starting site. */
    private VirtualTableScenario GetBattleScenario(String... characters) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"));
        for (var character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void SneakAttackUsedAddsOneToTotalBattleDestinyForEachScoutAndSpy() {
        var scn = GetBattleScenario("irol", "grond", "misik"); // total ability 5
        scn.DSPlayCard(scn.GetDSCard("card"), "total battle destiny");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        scn.PrepareDSDestiny(4);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(4 + 3, scn.GetDSTotalDestiny());
    }

    @Test
    public void SneakAttackUsedAddsAtMostSix() {
        var scn = GetBattleScenario("irol", "grond", "drelosyn", "biker", "b2", "misik", "oberk");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Add 6 to total battle destiny"));
    }

    @Test
    public void SneakAttackUsedNeedsAllYourAbilityToBeProvidedByScoutsOrSpies() {
        var scn = GetBattleScenario("irol", "vader");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "power"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "total battle destiny"));
    }

    @Test
    public void SneakAttackLostMakesYourUniqueScoutsAndSpiesPowerPlusOneForRemainderOfTurn() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var irol = scn.GetDSCard("irol");
        var biker = scn.GetDSCard("biker"); // not unique
        var vader = scn.GetDSCard("vader"); // not a scout or spy
        var leia = scn.GetLSCard("leia"); // opponent's unique spy
        scn.StartGame();
        scn.MoveCardsToLocation(site, irol, biker, vader, leia);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        int bikerPower = scn.GetPower(biker);
        scn.DSPlayCard(scn.GetDSCard("card"), "power");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        assertEquals(2 + 1, scn.GetPower(irol));
        assertEquals(bikerPower, scn.GetPower(biker));
        assertEquals(6, scn.GetPower(vader));
        assertEquals(3, scn.GetPower(leia));
        scn.SkipToLSTurn();
        assertEquals(2, scn.GetPower(irol));
    }
}
