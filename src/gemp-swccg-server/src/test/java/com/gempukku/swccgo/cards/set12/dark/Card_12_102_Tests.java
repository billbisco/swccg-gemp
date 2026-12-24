package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("clash", "5_38");
                    put("depa", "12_4");
                    put("lsaber", "1_155");
                }},
                new HashMap<>() {{
                    put("maul", "12_102");
                    put("saber", "11_99");
                    put("vader", "1_168");
                    put("vsaber", "1_324");
                    put("dock", "12_166");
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
    public void DarthMaulYoungApprenticeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maul").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.SITH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MAUL);
        }});
    }

    /** Dark Side deploys Maul to the site for exactly this much Force. */
    private void DSDeploysMaul(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToDSHand(maul);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(maul, site);
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void DarthMaulYoungApprenticeDeploysForTwoLessToCoruscant() {
        var scn = GetScenario();
        var dock = scn.GetDSCard("dock");

        scn.StartGame();
        scn.MoveLocationToTable(dock);
        DSDeploysMaul(scn, dock, 5);
    }

    @Test
    public void DarthMaulYoungApprenticeDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSDeploysMaul(scn, site, 7);
    }

    @Test
    public void DarthMaulYoungApprenticeIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, maul);
        assertEquals(5, q.getImmunityToAttritionLessThan(scn.gameState(), maul), scn.epsilon);
    }

    /** This character swings the lightsaber at the target in battle and draws these destinies. */
    private void DSSwingsAt(VirtualTableScenario scn, PhysicalCardImpl swinger, PhysicalCardImpl weapon, PhysicalCardImpl target, int first, int second) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, swinger, target);
        scn.AttachCardsTo(swinger, weapon);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(weapon);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void DarthMaulYoungApprenticeAddsOneToEachWeaponDestinyDrawWhenSwingingLightsaberAtJedi() {
        var scn = GetScenario();
        //test1: 3 + 1 and 2 + 1 against Obi-Wan's 6
        var obiwan = scn.GetLSCard("obiwan");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        DSSwingsAt(scn, maul, saber, obiwan, 3, 2);
        assertTrue(obiwan.isHit()); //test1
    }

    @Test
    public void DarthMaulYoungApprenticeAddsNoMoreThanOneToEachWeaponDestinyDraw() {
        var scn = GetScenario();
        //test1: 2 + 1 and 2 + 1 only equal Obi-Wan's 6
        var obiwan = scn.GetLSCard("obiwan");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        DSSwingsAt(scn, maul, saber, obiwan, 2, 2);
        assertFalse(obiwan.isHit()); //test1
    }

    @Test
    public void DarthMaulYoungApprenticeAddsNothingWhenSwingingAtOtherCharacters() {
        var scn = GetScenario();
        //test1: 2 and 2 only equal Luke's 4
        var luke = scn.GetLSCard("luke");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        DSSwingsAt(scn, maul, saber, luke, 2, 2);
        assertFalse(luke.isHit()); //test1
    }

    @Test
    public void DarthMaulYoungApprenticeMakesJediMasterHitDuringBattlePowerMinusThreeForRemainderOfBattle() {
        var scn = GetScenario();
        //test1: Depa Billaba has power 4
        var depa = scn.GetLSCard("depa");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        DSSwingsAt(scn, maul, saber, depa, 7, 7);
        assertTrue(depa.isHit());
        assertEquals(4 - 3, scn.GetPower(depa)); //test1
    }

    @Test
    public void DarthMaulYoungApprenticeDoesNotReducePowerOfOtherJediHit() {
        var scn = GetScenario();
        //test1: Obi-Wan is a Jedi, not a Jedi Master
        var obiwan = scn.GetLSCard("obiwan");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        DSSwingsAt(scn, maul, saber, obiwan, 7, 7);
        assertTrue(obiwan.isHit());
        assertEquals(5, scn.GetPower(obiwan)); //test1
    }

    @Test
    public void DarthMaulYoungApprenticeDoesNotReducePowerOfJediMasterHitByAnotherCharacter() {
        var scn = GetScenario();
        var depa = scn.GetLSCard("depa");
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");
        var vsaber = scn.GetDSCard("vsaber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, maul);
        DSSwingsAt(scn, vader, vsaber, depa, 7, 7);
        assertTrue(depa.isHit());
        assertEquals(4, scn.GetPower(depa));
    }

    @Test
    public void DarthMaulYoungApprenticeIsImmuneToClashOfSabers() {
        var scn = GetScenario();
        //test1: Vader may be targeted, Maul may not
        var luke = scn.GetLSCard("luke");
        var clash = scn.GetLSCard("clash");
        var lsaber = scn.GetLSCard("lsaber");
        var maul = scn.GetDSCard("maul");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, maul, vader, luke);
        scn.AttachCardsTo(maul, saber);
        scn.AttachCardsTo(luke, lsaber);
        scn.MoveCardsToLSHand(clash);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSPlayCard(clash, "Prevent");
        assertTrue(scn.LSHasCardChoiceAvailable(vader));
        assertFalse(scn.LSHasCardChoiceAvailable(maul));
    }
}
