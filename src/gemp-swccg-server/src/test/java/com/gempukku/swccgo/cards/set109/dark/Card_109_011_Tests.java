package com.gempukku.swccgo.cards.set109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_109_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("wioslea", "1_33");
                }},
                new HashMap<>() {{
                    put("card", "109_11");
                    put("evazan", "1_176");
                    put("trooper", "1_194");
                    put("bolt", "1_205");
                    put("vader", "1_168");
                    put("droid", "1_193");
                }},
                15, 15,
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
    public void IG88WithRiotGunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(4, card.getPower(), scn.epsilon);
        assertTrue(card.hasArmorAttribute());
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PILOT);
            add(Icon.PREMIUM);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASSASSIN);
        }});
    }

    private int DSBattleDestiniesWith(VirtualTableScenario scn, PhysicalCardImpl companion) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        if (companion != null) {
            scn.MoveCardsToLocation(site, companion);
        }
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void IG88WithRiotGunInitiatesBattleAndAddsBattleDestinyIfAloneOrWithYourOtherBountyHunter() {
        //test1: alone, though a droid
        //test2: with Feltipern Trevagg
        //test3: not with a stormtrooper
        var scn = GetScenario();
        assertEquals(1, DSBattleDestiniesWith(scn, null)); //test1
        var scn2 = GetScenario();
        assertEquals(1, DSBattleDestiniesWith(scn2, scn2.GetDSCard("evazan"))); //test2
        var scn3 = GetScenario();
        assertEquals(0, DSBattleDestiniesWith(scn3, scn3.GetDSCard("trooper"))); //test3
    }

    private void FiresRiotGunAtLuke(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        var ig88 = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(site, ig88, luke);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        int before = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(ig88);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(before, scn.GetDSForcePileCount());
    }

    @Test
    public void IG88WithRiotGunCapturesCharacterWhenDestinyPlusOneExceedsDefenseValue() {
        //test1: 4 + 1 against Luke's 4, for free
        var scn = GetScenario();
        FiresRiotGunAtLuke(scn, 4);
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive()); //test1
    }

    @Test
    public void IG88WithRiotGunDoesNotCaptureWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        FiresRiotGunAtLuke(scn, 3);
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
    }

    @Test
    public void IG88WithRiotGunIsImmuneToRestrainingBolt() {
        var scn = GetScenario();
        var bolt = scn.GetDSCard("bolt");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("droid"));
        scn.MoveCardsToDSHand(bolt);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bolt);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("droid")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void IG88WithRiotGunMayNotBePurchasedByWioslea() {
        var scn = GetScenario();
        //test1: another droid may be targeted, IG-88 may not
        var wioslea = scn.GetLSCard("wioslea");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), wioslea);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertFalse(scn.LSCardActionAvailable(wioslea)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(wioslea)); //test1
    }
}
