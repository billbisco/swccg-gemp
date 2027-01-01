package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_103_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("lando", "5_5");
                    put("found", "4_51");
                    put("obiwan", "1_21");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("anxiety", "3_103");
                    put("missing", "3_126");
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("vader", "1_168");
                    put("hoth", "3_143");
                    put("nightfall", "1_230");
                    put("exhaustion", "3_123");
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
    public void HighAnxietyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anxiety").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side makes Luke, alone at Hoth: Defensive Perimeter, missing with He Hasn't Come Back Yet and may respond to that. */
    private void LukeGoesMissing(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var lando = scn.GetLSCard("lando");
        var han = scn.GetLSCard("han");
        var anxiety = scn.GetDSCard("anxiety");
        var missing = scn.GetDSCard("missing");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(perimeter, luke);
        scn.MoveCardsToLocation(ridge, leia, lando, trooper);
        scn.MoveCardsToLocation(site, han);
        scn.MoveCardsToDSHand(anxiety, missing);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(missing);
        scn.PrepareDSDestiny(7);
        scn.DSChooseCard(luke);
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(anxiety)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(luke.isMissing());
    }

    @Test
    public void HighAnxietyDeploysOnRebelOfAbilityMoreThanTwoOnSamePlanet() {
        var scn = GetScenario();
        //test1: not an alien, a Rebel of ability 1 or one on another planet
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var lando = scn.GetLSCard("lando");
        var han = scn.GetLSCard("han");
        var anxiety = scn.GetDSCard("anxiety");

        scn.StartGame();
        LukeGoesMissing(scn);
        scn.DSDeployCard(anxiety);
        assertTrue(scn.DSHasCardChoiceAvailable(leia));
        assertTrue(scn.DSHasCardChoicesNotAvailable(lando, trooper, han)); //test1
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(leia, anxiety));
    }

    private void AnxietyOnLeia(VirtualTableScenario scn) {
        var leia = scn.GetLSCard("leia");
        var anxiety = scn.GetDSCard("anxiety");
        LukeGoesMissing(scn);
        scn.DSDeployCard(anxiety);
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
    }

    @Test
    public void HighAnxietyKeepsRebelOutOfBattle() {
        var scn = GetScenario();
        //test1: Lando battles without her
        var leia = scn.GetLSCard("leia");
        var lando = scn.GetLSCard("lando");
        var ridge = scn.GetDSCard("ridge");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        AnxietyOnLeia(scn);
        scn.MoveCardsToLocation(ridge, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(ridge);
        assertTrue(scn.IsParticipatingInBattle(lando));
        assertFalse(scn.IsParticipatingInBattle(leia)); //test1
    }

    @Test
    public void HighAnxietyIsCanceledIfMissingCharacterIsFound() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var found = scn.GetLSCard("found");
        var obiwan = scn.GetLSCard("obiwan");
        var anxiety = scn.GetDSCard("anxiety");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        AnxietyOnLeia(scn);
        scn.MoveCardsToLocation(chasm, obiwan);
        scn.MoveCardsToLSHand(found);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSPlayCard(found);
        scn.LSChooseCard(luke);
        scn.PassAllResponsesUntil("");
        assertFalse(luke.isMissing());
        assertInZone(Zone.LOST_PILE, anxiety);
    }

    @Test
    public void HighAnxietyIsCanceledIfMissingCharacterIsLost() {
        var scn = GetScenario();
        //test1: Exhaustion makes Luke lost under Sunsdown
        var luke = scn.GetLSCard("luke");
        var anxiety = scn.GetDSCard("anxiety");
        var hoth = scn.GetDSCard("hoth");
        var nightfall = scn.GetDSCard("nightfall");
        var exhaustion = scn.GetDSCard("exhaustion");

        scn.StartGame();
        AnxietyOnLeia(scn);
        scn.MoveLocationToTable(hoth);
        scn.AttachCardsTo(hoth, nightfall);
        scn.MoveCardsToDSHand(exhaustion);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(exhaustion, "lost");
        scn.DSChooseCard(luke);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, luke, anxiety); //test1
    }

    @Test
    public void HighAnxietyCannotDeployWhenCharacterOfAbilityTwoOrLessGoesMissing() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var anxiety = scn.GetDSCard("anxiety");
        var missing = scn.GetDSCard("missing");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(perimeter, trooper);
        scn.MoveCardsToLocation(ridge, leia);
        scn.MoveCardsToDSHand(anxiety, missing);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(missing);
        scn.PrepareDSDestiny(7);
        scn.DSChooseCard(trooper);
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(anxiety));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(trooper.isMissing());
    }
}
