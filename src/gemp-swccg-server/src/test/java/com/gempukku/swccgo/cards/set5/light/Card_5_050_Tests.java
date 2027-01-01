package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("higherGround", "5_50");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void HigherGroundStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("higherGround").getBlueprint();

        assertEquals("Higher Ground", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void StartBattle(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("higherGround"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
    }

    @Test
    public void HigherGroundMakesAnOpponentsCharacterPowerMinusFourInsteadOfFiringAWeapon() {
        //test1: only opponent's characters present may be chosen
        //test2: power -4 until end of turn
        //test3: the weapon may not be fired as well
        //test4: Used
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var higherGround = scn.GetLSCard("higherGround");
        var blaster = scn.GetLSCard("blaster");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");

        StartBattle(scn);
        int power = scn.GetPower(vader);
        scn.LSPlayUsedInterrupt(higherGround);
        scn.LSChooseCard(blaster);
        assertTrue(scn.LSHasCardChoicesAvailable(vader, stormtrooper)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(Math.max(0, power - 4), scn.GetPower(vader)); //test2
        assertInZone(Zone.USED_PILE, higherGround); //test4
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(blaster, "Fire")); //test3
    }

    @Test
    public void HigherGroundNeedsACharacterWeaponThatMayStillBeFired() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var higherGround = scn.GetLSCard("higherGround");

        StartBattle(scn);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSPlayUsedInterruptAvailable(higherGround));
    }

    @Test
    public void HigherGroundCancelsABattleDestinyJustDrawnForThreeForce() {
        //test1: 3 Force and Lost
        //test2: opponent has no battle destiny
        var scn = GetScenario();
        var higherGround = scn.GetLSCard("higherGround");

        StartBattle(scn);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        for (int i = 0; i < 40 && !(scn.DSDecisionAvailable("battle destiny") && !scn.GetCurrentDecision().getText().contains("esponse")); i++) {
            if (scn.LSDecisionAvailable("Do you want to draw")) {
                scn.LSChooseNo();
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        scn.DSChooseYes();
        int force = scn.GetLSForcePileCount();
        for (int i = 0; i < 20 && !scn.GetLSAvailableActions().toString().contains("Cancel battle destiny"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(higherGround, "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.LOST_PILE, higherGround); //test1
        assertEquals(0, scn.GetDSTotalDestiny()); //test2
    }
}
