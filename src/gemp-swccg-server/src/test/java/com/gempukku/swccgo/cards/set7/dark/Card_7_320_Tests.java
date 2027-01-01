package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dr. Evazan's Sawed-off Blaster */
public class Card_7_320_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("speeder", "3_69"); // Snowspeeder
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "7_320"); // Dr. Evazan's Sawed-off Blaster
                    put("evazan", "1_172"); // Dr. Evazan
                    put("trooper", "1_194"); // Stormtrooper
                    put("miner", "5_102"); // Tibanna Gas Miner
                    put("dining", "5_168"); // Cloud City: Dining Room
                    put("sniper", "10_47"); // Sniper & Dark Strike
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DrEvazansSawedOffBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dr. Evazan's Sawed-off Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
    }

    private VirtualTableScenario GetWeaponInHand(String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : characters)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(name));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    private int GetForceUsedToDeployOn(String character) {
        var scn = GetWeaponInHand("evazan", "trooper", "miner");
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("miner")));
        scn.DSChooseCard(scn.GetDSCard(character));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(character), scn.GetDSCard("card")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DrEvazansSawedoffBlasterDeploysForFreeOnDrEvazanOrForThreeForceOnYourOtherWarrior() {
        assertEquals(0, GetForceUsedToDeployOn("evazan"));
        assertEquals(3, GetForceUsedToDeployOn("trooper"));
    }

    /** Light initiates a battle at the site of your character while you hold the weapon. */
    private VirtualTableScenario GetBattleInitiatedByOpponent(String character) {
        var scn = GetWeaponInHand(character);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void DrEvazansSawedoffBlasterMayDeployOnDrEvazanAsReact() {
        var scn = GetBattleInitiatedByOpponent("evazan");
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("evazan"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("evazan"), scn.GetDSCard("card")));
    }

    @Test
    public void DrEvazansSawedoffBlasterMayNotDeployOnOtherWarriorAsReact() {
        var scn = GetBattleInitiatedByOpponent("trooper");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Your battle phase: a trooper with the weapon battles Leia, and the first shot with the given destiny is resolved. */
    private VirtualTableScenario GetFiredAtLeia(int destiny) {
        var scn = GetWeaponInHand("trooper");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(scn.GetLSCard("leia")));
        FireAt(scn, "leia", destiny);
        scn.DSExpectDecision("repeatedly fire");
        return scn;
    }

    private void FireAt(VirtualTableScenario scn, String target, int destiny) {
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void DrEvazansSawedoffBlasterHitsWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetFiredAtLeia(3);
        assertTrue(scn.GetLSCard("leia").isHit());
        scn = GetFiredAtLeia(2);
        assertFalse(scn.GetLSCard("leia").isHit());
    }

    @Test
    public void DrEvazansSawedoffBlasterMayFireRepeatedlyForTwoForceEachTime() {
        var scn = GetFiredAtLeia(2);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("leia").isHit());
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.DSExpectDecision("repeatedly fire");
    }

    @Test
    public void DrEvazansSawedoffBlasterStopsFiringWhenYouDeclineToFireAgain() {
        var scn = GetFiredAtLeia(2);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("leia").isHit());
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    /** Your control phase: a trooper fires the weapon with an Interrupt. */
    private VirtualTableScenario GetTargetsOutsideBattle() {
        var scn = GetWeaponInHand("trooper");
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("speeder"));
        scn.MoveCardsToLocation(scn.GetDSCard("dining"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sniper"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("sniper"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassCardPlayResponses();
        return scn;
    }

    @Test
    public void DrEvazansSawedoffBlasterMayTargetCharacterAtSameOrAdjacentSite() {
        var scn = GetTargetsOutsideBattle();
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("speeder"), scn.GetLSCard("trooper")));
    }
}
