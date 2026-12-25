package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_145_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "5_145";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("blaster", "1_153");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("fett", "5_91");
                    put("jungle", "1_298");
                    put("shield", CardId());
                }},
                30, 30,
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
    public void HumanShieldStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Human Shield", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(5, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    /** Passes from the end of the weapon destiny draw to the moment the card may be played. */
    protected void PassToHumanShieldWindow(VirtualTableScenario scn) {
    }

    @Test
    public void HumanShieldUsedMakesCaptiveHitInsteadOfImperialEscort() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        //test1: captive lost; test2: the Imperial is not 'hit'; test3: Used Interrupt
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, tarkin, luke);
        scn.AttachCardsTo(luke, blaster);
        scn.CaptureCardWith(tarkin, leia);
        scn.MoveCardsToDSHand(shield);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(tarkin);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        PassToHumanShieldWindow(scn);
        assertTrue(scn.DSPlayUsedInterruptAvailable(shield));
        scn.DSPlayUsedInterrupt(shield);
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, leia); //test1
        assertFalse(tarkin.isHit()); //test2
        assertInZone(Zone.USED_PILE, shield); //test3
    }

    @Test
    public void HumanShieldLostForfeitsOnlyCaptivesPresentAtTheBattle() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var jungle = scn.GetDSCard("jungle");
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        //test1: a captive elsewhere may not be forfeited; test2: captive here is lost and reduces battle damage; test3: Lost Interrupt
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(site, stormtrooper, luke);
        scn.MoveCardsToLocation(jungle, vader);
        scn.CaptureCardWith(stormtrooper, leia);
        scn.CaptureCardWith(vader, han);
        scn.MoveCardsToDSHand(shield);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        int damage = scn.GetUnpaidDSBattleDamage();
        assertEquals(2, damage);
        scn.DSPlayLostInterrupt(shield);
        assertTrue(scn.DSHasCardChoiceNotAvailable(han)); //test1
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, leia); //test2
        assertInZone(Zone.LOST_PILE, shield); //test3
    }

    @Test
    public void HumanShieldLostIsNotPlayableWithNoCaptiveAtTheBattle() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var jungle = scn.GetDSCard("jungle");
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(site, stormtrooper, luke);
        scn.MoveCardsToLocation(jungle, vader);
        scn.CaptureCardWith(vader, han);
        scn.MoveCardsToDSHand(shield);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
    }
}
