package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lando With Vibro-Ax */
public class Card_112_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "112_3"); // Lando With Vibro-Ax
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194"); // Stormtrooper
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
    public void LandoWithVibroAxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando With Vibro-Ax", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LANDO);
        }});
    }
    @Test
    public void LandoWithVibroAxDeploysForTwoLessOnTatooineOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.DrainLSForcePileTo(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void LandoWithVibroAxDeploysForSixElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 6, scn.GetLSForcePileCount());
    }
    private VirtualTableScenario Swing(PhysicalCardImpl site, VirtualTableScenario scn, int own, int opponents) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        scn.DrainLSForcePileTo(0);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(own);
        scn.PrepareDSDestiny(opponents);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LandoWithVibroAxAddsOneBattleDestinyAtTatooineSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LandoWithVibroAxAddsNoBattleDestinyElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LandoWithVibroAxVibroAxExcludesTargetForFreeIfDestinyPlusFourIsMoreThanPowerPlusOpponentsDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        Swing(scn.GetDSStartingLocation(), scn, 4, 1);
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("storm"), scn.GetLSCard("card")));
    }

    @Test
    public void LandoWithVibroAxVibroAxFailsOnTie() {
        var scn = GetScenario();
        scn.StartGame();
        Swing(scn.GetDSStartingLocation(), scn, 3, 1);
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
    }
}
