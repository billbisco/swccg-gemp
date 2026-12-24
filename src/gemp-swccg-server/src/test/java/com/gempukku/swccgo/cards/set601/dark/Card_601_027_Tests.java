package com.gempukku.swccgo.cards.set601.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment (V) (Legacy Block 8.1, 1281_17 / 601_27); text per the Virtual Cards Master List (2014) and card image. */
public class Card_601_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sonic", "601_27");
                    put("prison", "1_284");
                    put("kithaba", "6_111");
                    put("slaver", "1281_4");
                    put("ig88", "4_101");
                    put("ventress", "221_8");
                }},
                20,
                20,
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
    public void SonicBombardmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sonic").getBlueprint();
        
        assertEquals("Sonic Bombardment", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_8);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SonicBombardmentVTextNamesAStarfighter() {
        var card = GetScenario().GetDSCard("sonic").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals("Once per game, ▲ a prison. OR Use 1 Force to ▲ a non-droid assassin (or slaver) of ability < 5. OR During battle involving an assassin, opponent's battle destiny draws are -1. OR Cancel opponent's attempt to modify the power of a starfighter piloted by your alien.", card.getGameText());
    }

    @Test
    public void SonicBombardmentVTakesAPrisonIntoHandForFreeOncePerGame() {
        //test1: only the prison may be chosen
        //test2: no Force is used, Interrupt is Used
        //test3: not again this game
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sonic, "Take a prison");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(prison);
        scn.PassAllResponses();
        assertInHand(prison);
        assertEquals(force, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, sonic); //test2

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(sonic, "Take a prison")); //test3
        assertTrue(scn.DSCardPlayAvailable(sonic, "Take an assassin")); //test3
    }

    @Test
    public void SonicBombardmentVUses1ForceToTakeANonDroidAssassinOrSlaverOfAbilityLessThan5() {
        //test1: assassin of ability 2 and slaver may be chosen
        //test2: droid assassin and assassin of ability 5 may not
        //test3: 1 Force used
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var kithaba = scn.GetDSCard("kithaba");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sonic, "Take an assassin");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test2
        assertTrue(scn.DSHasCardChoicesAvailable(kithaba, scn.GetDSCard("slaver"))); //test1
        scn.DSChooseCard(kithaba);
        scn.PassAllResponses();
        assertInHand(kithaba);
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test3
    }

    @Test
    public void SonicBombardmentVSubtracts1FromOpponentsBattleDestinyWhenAnAssassinIsInBattle() {
        //test1: opponent's battle destiny is -1
        //test2: your own is not
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var kithaba = scn.GetDSCard("kithaba");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, kithaba, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(sonic, "Affect");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny()); //test1
        assertEquals(4, scn.GetDSTotalDestiny()); //test2
    }

    @Test
    public void SonicBombardmentVMayNotAffectBattleDestinyWithoutAnAssassin() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(sonic, "Affect"));
    }
}
