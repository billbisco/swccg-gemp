package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_260_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("xwing2", "1_146");
                    put("cannon", "7_162");
                }},
                new HashMap<>() {{
                    put("relentless", "7_260");
                    put("devastator", "1_301");
                    put("turbolaser", "1_323");
                    put("tie", "1_304");
                    put("black3", "1_300");
                    put("laser", "7_324");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RelentlessPursuitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("relentless").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The Devastator meets an X-wing and a Corellian Corvette at Dantooine; Dark Side holds Relentless Pursuit. */
    private void Meet(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var relentless = scn.GetDSCard("relentless");
        var devastator = scn.GetDSCard("devastator");
        scn.MoveCardsToDSHand(relentless);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), devastator, xwing, corvette);
    }

    @Test
    public void RelentlessPursuitLosesOneForceToResetPowerOfOneOpponentsStarshipInBattle() {
        var scn = GetScenario();
        //test1: only opponent's starships in this battle may be chosen
        //test2: you lose 1 Force
        //test3: power 0 this battle, back afterwards
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var xwing2 = scn.GetLSCard("xwing2");
        var relentless = scn.GetDSCard("relentless");
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        scn.StartGame();
        Meet(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing2);
        scn.AttachCardsTo(devastator, turbolaser);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int power = scn.GetPower(corvette);
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPlayCard(relentless);
        assertTrue(scn.DSHasCardChoicesAvailable(xwing, corvette));
        assertTrue(scn.DSHasCardChoicesNotAvailable(xwing2, devastator)); //test1
        scn.DSChooseCard(corvette);
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("Choose Force to lose"));
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining()); //test2
        assertEquals(0, scn.GetPower(corvette)); //test3
        assertEquals(3, scn.GetPower(xwing));
        assertInZone(Zone.LOST_PILE, relentless);
        scn.SkipToDamageSegment(false);
        while (scn.AwaitingLSBattleDamagePayment()) {
            scn.LSPayBattleDamageFromReserveDeck();
        }
        assertFalse(scn.IsActiveBattle());
        assertEquals(power, scn.GetPower(corvette));
    }

    @Test
    public void RelentlessPursuitNeedsYourPilotedStarshipArmedWithAStarshipWeaponInTheBattle() {
        var scn = GetScenario();
        //test1: Devastator unarmed, Black 3 armed but unpiloted
        var relentless = scn.GetDSCard("relentless");
        var black3 = scn.GetDSCard("black3");
        var laser = scn.GetDSCard("laser");
        scn.StartGame();
        Meet(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), black3);
        scn.AttachCardsTo(black3, laser);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardPlayAvailable(relentless)); //test1
    }

    @Test
    public void RelentlessPursuitIgnoresYourArmedStarshipOutsideTheBattle() {
        var scn = GetScenario();
        var relentless = scn.GetDSCard("relentless");
        var tie = scn.GetDSCard("tie");
        var laser = scn.GetDSCard("laser");
        scn.StartGame();
        Meet(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tie);
        scn.AttachCardsTo(tie, laser);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardPlayAvailable(relentless));
    }

    @Test
    public void RelentlessPursuitCannotResetPowerOutsideBattle() {
        var scn = GetScenario();
        var relentless = scn.GetDSCard("relentless");
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        scn.StartGame();
        Meet(scn);
        scn.AttachCardsTo(devastator, turbolaser);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(relentless));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(relentless));
    }

    @Test
    public void RelentlessPursuitPlacesOpponentsStarshipJustHitInLostPile() {
        var scn = GetScenario();
        //test1: lost at once, during the weapons segment
        //test2: no Force lost for it
        var xwing = scn.GetLSCard("xwing");
        var relentless = scn.GetDSCard("relentless");
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        scn.StartGame();
        Meet(scn);
        scn.AttachCardsTo(devastator, turbolaser);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(turbolaser);
        scn.DSChooseCard(xwing);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(relentless));
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPlayCard(relentless);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, xwing, relentless); //test1
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(life, scn.GetDSLifeForceRemaining()); //test2
    }

    @Test
    public void RelentlessPursuitCannotPlaceStarshipInLostPileWhenShotMissed() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var relentless = scn.GetDSCard("relentless");
        var devastator = scn.GetDSCard("devastator");
        var turbolaser = scn.GetDSCard("turbolaser");
        scn.StartGame();
        Meet(scn);
        scn.AttachCardsTo(devastator, turbolaser);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(turbolaser);
        scn.DSChooseCard(xwing);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardPlayAvailable(relentless, "lost"));
            return scn.AwaitingLSWeaponsSegmentActions();
        });
        assertAtLocation(scn.GetDSStartingLocation(), xwing);
    }

    @Test
    public void RelentlessPursuitCannotPlaceYourOwnHitStarshipInLostPile() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var cannon = scn.GetLSCard("cannon");
        var relentless = scn.GetDSCard("relentless");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToDSHand(relentless);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, tie);
        scn.AttachCardsTo(xwing, cannon);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(cannon);
        scn.LSChooseCard(tie);
        scn.LSDecided(0);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardPlayAvailable(relentless));
            return tie.isHit();
        });
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
