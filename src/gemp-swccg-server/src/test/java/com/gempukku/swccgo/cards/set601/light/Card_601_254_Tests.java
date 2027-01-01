package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_254_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "601_254");
                    put("warrior", "11_8"); // Padme Naberrie (Republic warrior)
                    put("other", "1_19"); // Luke Skywalker (warrior, not Republic)
                    put("unarmed", "12_34"); // Yarua (Republic, no warrior)
                }},
                new HashMap<>() {{
                    put("victim", "8_94"); // Commander Igar (defense value 3)
                    put("vehicle", "1104_30"); // Blizzard Scout 1 (armor 4)
                    put("extra", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BlasterRifleStatsAreCorrect() {
        /**
         * Title: Blaster Rifle
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Weapon, Episode I, Legacy Block 9
         * Keywords: Blaster Rifle
         * Set: Virtual Block 9
         * Lore: BlasTech E-11 blaster rifle. Standard issue for Imperial forces. So numerous that many have been stolen by Rebels. Extendable stock. Carries energy for 100 shots.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rifle").getBlueprint();

        assertEquals("Blaster Rifle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("BlasTech E-11 blaster rifle. Standard issue for Imperial forces. So numerous that many have been stolen by Rebels. Extendable stock. Carries energy for 100 shots.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_9);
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
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"), scn.GetLSCard("other"), scn.GetLSCard("unarmed"), scn.GetDSCard("victim"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rifle"));
        LSReady(scn, 3);
        int force = scn.GetLSForcePileCount(), power = scn.GetPower(scn.GetLSCard("warrior"));
        scn.LSDeployCard(scn.GetLSCard("rifle"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("warrior")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("other"), scn.GetLSCard("unarmed"), scn.GetDSCard("victim")));
        scn.LSChooseCard(scn.GetLSCard("warrior"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("warrior"), scn.GetLSCard("rifle")));
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("warrior")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario Fire(String target, int destiny) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"), scn.GetDSCard(target), scn.GetDSCard("extra"));
        scn.AttachCardsTo(scn.GetLSCard("warrior"), scn.GetLSCard("rifle"));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 30 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void BlasterRifleAddsOneToDestinyAgainstCharacterForFree() {
        //test1: destiny 3 + 1 > 3; test2: destiny 2 + 1 = 3
        assertTrue(Fire("victim", 3).GetDSCard("victim").isHit()); //test1
        assertFalse(Fire("victim", 2).GetDSCard("victim").isHit()); //test2
    }

    @Test
    public void BlasterRifleAddsTwoToDestinyAgainstVehicle() {
        assertTrue(Fire("vehicle", 3).GetDSCard("vehicle").isHit());
        assertFalse(Fire("vehicle", 2).GetDSCard("vehicle").isHit());
    }

    @Test
    public void BlasterRifleTargetHitMayNotBeUsedToSatisfyAttrition() {
        for (int destiny : new int[]{3, 2}) {
            var scn = Fire("victim", destiny);
            assertEquals(destiny == 3, scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("victim")));
        }
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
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
