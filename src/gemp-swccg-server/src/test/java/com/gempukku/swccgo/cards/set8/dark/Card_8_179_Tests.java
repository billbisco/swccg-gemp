package com.gempukku.swccgo.cards.set8.dark;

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

/** Scout Blaster */
public class Card_8_179_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "8_179"); // Scout Blaster
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("trooper", "1_194"); // Stormtrooper
                    put("miner", "5_102"); // Tibanna Gas Miner
                    put("spy", "1_195"); // Tonnika Sisters
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScoutBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Scout Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.ENDOR);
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
        scn.DSActivateForceCheat(3);
        return scn;
    }

    private int GetForceUsedToDeployOn(String character) {
        var scn = GetWeaponInHand("scout", "trooper", "miner");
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
    public void ScoutBlasterDeploysForFreeOnBikerScoutOrForTwoForceOnYourOtherWarrior() {
        assertEquals(0, GetForceUsedToDeployOn("scout"));
        assertEquals(2, GetForceUsedToDeployOn("trooper"));
    }

    @Test
    public void ScoutBlasterMayDeployAsReact() {
        var scn = GetWeaponInHand("trooper");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** Your character fires the weapon at Leia in a battle, drawing the given destiny; the Force used is checked. */
    private boolean IsLeiaHit(String shooter, int destiny, int cost) {
        var scn = GetWeaponInHand(shooter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("speeder"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(scn.GetLSCard("leia")));
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("speeder")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertEquals(force - cost, scn.GetDSForcePileCount());
        return scn.GetLSCard("leia").isHit();
    }

    @Test
    public void ScoutBlasterHitsWhenDestinyExceedsDefenseValueForOneForce() {
        assertTrue(IsLeiaHit("trooper", 4, 1));
        assertFalse(IsLeiaHit("trooper", 3, 1));
    }

    @Test
    public void ScoutBlasterFiresForFreeWhenFiredByYourScoutOrSpy() {
        assertTrue(IsLeiaHit("scout", 4, 0));
        assertTrue(IsLeiaHit("spy", 4, 0));
    }
}
