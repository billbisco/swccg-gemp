package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_163o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droid", "1_25");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("fivedesix", "1_163o");
                    put("motti", "1_164");
                    put("vader", "1_168");
                    put("mouse", "1_188");
                    put("kessel", "1_288");
                    put("mines", "2_125");
                    put("other", "1_194");
                    put("trooper", "1_194");
                    put("tatooine", "1_289");
                    put("sunsdown", "1_230");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    @Test
    public void FivedesixPrintedStatsAreCorrect() {
        /**
         * Title: 5D6-RA-7 (Fivedesix)
         * Side: Dark
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 2
         * Ability: 0
         * Forfeit: 5
         * Icons: Droid
         * Keywords: Spy
         * Set: Premiere Limited
         * Lore: Aide to Admiral Motti's staff. Foul-tempered and vindictive. Feared by other droids. A spy for the ISB. Secretly investigates Imperial officers whose loyalties are in question.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("fivedesix").getBlueprint();

        assertEquals("5D6-RA-7 (Fivedesix)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Aide to Admiral Motti's staff. Foul-tempered and vindictive. Feared by other droids. A spy for the ISB. Secretly investigates Imperial officers whose loyalties are in question.", card.getLore());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SERVANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void FivedesixPrintedIsPowerPlusOneAtSameSiteAsMotti() {
        //test1: Motti elsewhere; test2: Motti here
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fivedesix"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("fivedesix"))); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("fivedesix"))); //test2
    }

    @Test
    public void FivedesixPrintedMakesOpponentsDroidCostOneMoreHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fivedesix"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("droid"));
        LSReady(scn, 6);
        assertEquals(2, LSPays(scn, "droid", scn.GetDSStartingLocation()));
    }

    @Test
    public void FivedesixPrintedDoesNotChangeCostOfOpponentsDroidElsewhere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fivedesix"));
        scn.MoveCardsToLSHand(scn.GetLSCard("droid"));
        LSReady(scn, 6);
        assertEquals(1, LSPays(scn, "droid", scn.GetLSStartingLocation()));
    }

    @Test
    public void FivedesixPrintedMakesYourMouseDroidButNotYourTrooperCostOneMoreHere() {
        //test1: 'mouse' droid; test2: trooper
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fivedesix"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("other"));
        scn.AttachCardsTo(scn.GetDSCard("kessel"), scn.GetDSCard("mines"));
        scn.CaptureCardWith(scn.GetDSCard("other"), scn.GetLSCard("rebel"));
        scn.GetDSCard("mines").setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, scn.GetLSCard("rebel"), Filters.sameCardId(scn.GetLSCard("rebel")));
        scn.GetDSCard("mines").setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_2, null, scn.GetDSCard("other"), Filters.sameCardId(scn.GetDSCard("other")));
        scn.MoveCardsToDSHand(scn.GetDSCard("mouse"), scn.GetDSCard("trooper"));
        DSReady(scn, 6);
        assertEquals(1, DSPays(scn, "mouse", scn.GetDSStartingLocation())); //test1
        scn.LSPass();
        assertEquals(1, DSPays(scn, "trooper", scn.GetDSStartingLocation())); //test2
    }

    @Test
    public void FivedesixPrintedIsImmuneToAttritionOnlyDuringNighttimeConditions() {
        //test1: by day; test2: by night
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fivedesix"));
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("fivedesix")), scn.epsilon); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("sunsdown"));
        DSReady(scn, 4);
        scn.DSDeployCard(scn.GetDSCard("sunsdown"));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertTrue(scn.IsNighttimeAt(scn.GetDSStartingLocation()));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("fivedesix"))); //test2
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }
}
