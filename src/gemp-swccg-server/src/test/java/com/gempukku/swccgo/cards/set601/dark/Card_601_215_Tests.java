package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_215_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("victim", "1_11"); // Han Solo (defense value 3)
                    put("vehicle", "3_69"); // Snowspeeder (maneuver 4)
                    put("extra", "1_28");
                }},
                new HashMap<>() {{
                    put("rifle", "601_215");
                    put("warrior", "1_194"); // Stormtrooper (Imperial warrior)
                    put("other", "105_4"); // Boba Fett (warrior, no Imperial)
                    put("unarmed", "1_180"); // (Imperial, no warrior)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BlasterRifleStatsAreCorrect() {
        /**
         * Title: Blaster Rifle
         * Side: Dark
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Weapon, Legacy Block 6
         * Keywords: Blaster Rifle
         * Set: Virtual Block 6
         * Lore: Stormtrooper BlasTech E-11 blaster rifle. Can convert from a pistol to a rifle configuration by using extendable stock. Carries 100 shots. Military issue only.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();

        assertEquals("Blaster Rifle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Stormtrooper BlasTech E-11 blaster rifle. Can convert from a pistol to a rifle configuration by using extendable stock. Carries 100 shots. Military issue only.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BlasterRifleDeploysOnYourWarriorOfTheRightKindAndMakesItPowerPlusOne() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("warrior"), scn.GetDSCard("other"), scn.GetDSCard("unarmed"), scn.GetLSCard("victim"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rifle"));
        DSReady(scn, 3);
        int force = scn.GetDSForcePileCount(), power = scn.GetPower(scn.GetDSCard("warrior"));
        scn.DSDeployCard(scn.GetDSCard("rifle"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("warrior")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("other"), scn.GetDSCard("unarmed"), scn.GetLSCard("victim")));
        scn.DSChooseCard(scn.GetDSCard("warrior"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("warrior"), scn.GetDSCard("rifle")));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("warrior")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario Fire(String target, int destiny) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("warrior"), scn.GetLSCard(target), scn.GetLSCard("extra"));
        scn.AttachCardsTo(scn.GetDSCard("warrior"), scn.GetDSCard("rifle"));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void BlasterRifleAddsOneToDestinyAgainstCharacterForFree() {
        //test1: destiny 3 + 1 > 3; test2: destiny 2 + 1 = 3
        assertTrue(Fire("victim", 3).GetLSCard("victim").isHit()); //test1
        assertFalse(Fire("victim", 2).GetLSCard("victim").isHit()); //test2
    }

    @Test
    public void BlasterRifleAddsTwoToDestinyAgainstVehicle() {
        assertTrue(Fire("vehicle", 3).GetLSCard("vehicle").isHit());
        assertFalse(Fire("vehicle", 2).GetLSCard("vehicle").isHit());
    }

    @Test
    public void BlasterRifleTargetHitMayNotBeUsedToSatisfyAttrition() {
        for (int destiny : new int[]{3, 2}) {
            var scn = Fire("victim", destiny);
            assertEquals(destiny == 3, scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetLSCard("victim")));
        }
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
