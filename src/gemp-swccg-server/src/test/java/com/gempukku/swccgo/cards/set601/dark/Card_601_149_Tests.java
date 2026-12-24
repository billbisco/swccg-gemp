package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_149_Tests {
    /** Agents Of Black Sun started with Shada and No Bargain, or with Prince Xizor. */
    private static StartingSetup AgentsOfBlackSun(boolean shada) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("agents", "10_29"); // Agents Of Black Sun, [Reflections II]
                    put("city", "7_277"); // Coruscant: Imperial City
                    put("coruscant", "7_275"); // Coruscant
                    put("xizor", "10_45"); // Prince Xizor
                    put("shada", "601_148"); // Shada
                    put("bargain", "601_149"); // No Bargain
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                    if (scn.DSDecisionAvailable("Choose Xizor or Shada to deploy"))
                        scn.DSChooseCard(scn.GetDSCard(shada ? "shada" : "xizor"));
                    else if (scn.DSDecisionAvailable("On which side"))
                        scn.DSChoose("Left");
                    else
                        scn.PassResponses();
                }
            }
        };
    }

    private VirtualTableScenario GetScenario() {
        return GetScenario(true);
    }

    private VirtualTableScenario GetScenario(boolean shada) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                    put("mirax", "10_12"); // Mirax Terrik, a female alien
                    put("survivor", "1116_33"); // Jedi Survivor, a female alien who is not unique
                    put("blaster", "1_154"); // Han's Heavy Blaster Pistol
                }},
                new HashMap<>() {{
                    put("kitik", "1_183"); // Kitik Keed'kak
                    put("sisters", "1_195"); // Tonnika Sisters, female aliens
                    put("fett", "15_157"); // Boba Fett, an alien
                    put("guri", "10_41"); // Guri
                    put("virtualGuri", "226_5"); // Guri (V)
                    put("scum", "6_149"); // Scum And Villainy
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("tie", "1_304"); // TIE Fighter
                    put("stinger", "10_49"); // Stinger, [Independent], permanent pilot
                    put("aurra", "212_3"); // Aurra Sing With Blaster Rifle, [Permanent Weapon]
                    put("droid", "1_163"); // 5D6-RA-7 (Fivedesix), ability 0
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, AgentsOfBlackSun(shada),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NoBargainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bargain").getBlueprint();
        assertEquals("No Bargain", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NoBargainDeploysOnYourReflectionsTwoObjective() {
        //test1: with Shada at the start of the game
        //test2: from hand, on the Objective only
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("agents"), scn.GetDSCard("bargain"))); //test1
        assertAtLocation(scn.GetDSCard("city"), scn.GetDSCard("shada")); //test1

        var xizor = GetScenario(false);
        var bargain = xizor.GetDSCard("bargain");
        xizor.StartGame();
        assertAtLocation(xizor.GetDSCard("city"), xizor.GetDSCard("xizor"));
        xizor.MoveCardsToDSHand(bargain);
        xizor.SkipToPhase(Phase.DEPLOY);
        xizor.DSPlayCard(bargain);
        if (xizor.DSAnyDecisionsAvailable() && xizor.DSHasCardChoiceAvailable(xizor.GetDSCard("agents")))
            xizor.DSChooseCard(xizor.GetDSCard("agents"));
        xizor.PassAllResponses();
        assertTrue(xizor.IsAttachedTo(xizor.GetDSCard("agents"), bargain)); //test2
    }

    private boolean HasKeyword(VirtualTableScenario scn, PhysicalCardImpl card, Keyword keyword) {
        return scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), card, keyword);
    }

    @Test
    public void NoBargainMakesAlienFemalesMistrylAndBlackSunAgents() {
        var scn = GetScenario();
        var sisters = scn.GetDSCard("sisters");
        var mirax = scn.GetLSCard("mirax");
        var fett = scn.GetDSCard("fett");
        var aurra = scn.GetDSCard("aurra");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), sisters, fett, aurra, mirax);
        assertTrue(HasKeyword(scn, sisters, Keyword.MISTRYL));
        assertTrue(HasKeyword(scn, sisters, Keyword.BLACK_SUN_AGENT));
        assertTrue(HasKeyword(scn, mirax, Keyword.MISTRYL));
        assertFalse(HasKeyword(scn, fett, Keyword.MISTRYL));
        assertFalse(HasKeyword(scn, aurra, Keyword.MISTRYL));
    }

    @Test
    public void NoBargainLetsYouDeployOnlyMistrylAndIndependentStarshipsAmongCardsWithAbility() {
        var scn = GetScenario();
        //test1: a Mistryl, an [Independent] starship and a card without ability may be deployed
        //test2: not a character with ability who is no Mistryl (even a Black Sun agent), nor another starship with a permanent pilot
        //test3: opponent is not restricted
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sisters"), scn.GetDSCard("fett"), scn.GetDSCard("stinger"), scn.GetDSCard("tie"), scn.GetDSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("sisters"))); //test1
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("stinger"))); //test1
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("droid"))); //test1
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("fett"))); //test2
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tie"))); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("wedge"))); //test3
    }

    @Test
    public void NoBargainAddsToPowerOfMistrylExceptKitik() {
        var scn = GetScenario();
        //test1: +2 if unique
        //test2: +1 if not
        //test3: nothing for Kitik Keed'kak or a character who is no Mistryl
        var sisters = scn.GetDSCard("sisters");
        var kitik = scn.GetDSCard("kitik");
        var survivor = scn.GetLSCard("survivor");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), sisters, kitik, survivor, scn.GetDSCard("fett"));
        assertEquals(sisters.getBlueprint().getPower() + 2, scn.GetPower(sisters), scn.epsilon); //test1
        assertEquals(survivor.getBlueprint().getPower() + 1, scn.GetPower(survivor), scn.epsilon); //test2
        assertEquals(8, scn.GetPower(kitik)); //test3
        assertEquals(4, scn.GetPower(scn.GetDSCard("fett"))); //test3
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card);
    }

    @Test
    public void NoBargainMakesMistrylDeployForOneMoreWhileScumAndVillainyOnTable() {
        var scn = GetScenario();
        var sisters = scn.GetDSCard("sisters");
        var kitik = scn.GetDSCard("kitik");
        scn.StartGame();
        scn.MoveCardsToDSHand(sisters, kitik);
        assertEquals(2, DeployCost(scn, sisters), scn.epsilon);
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum")); // its deploy -1 needs all your ability to be provided by aliens
        assertEquals(3, DeployCost(scn, sisters), scn.epsilon);
        assertEquals(6, DeployCost(scn, kitik), scn.epsilon);
    }

    /** Does this character at a battleground site flip Agents Of Black Sun, with or without No Bargain on it? */
    private boolean FlipsWith(String name, boolean bargain) {
        var scn = GetScenario(bargain);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetDSCard("agents").isFlipped();
    }

    @Test
    public void NoBargainTreatsXizorAsShadaOnObjective() {
        assertTrue(FlipsWith("shada", true));
        assertFalse(FlipsWith("xizor", true));
        assertFalse(FlipsWith("shada", false));
        assertTrue(FlipsWith("xizor", false));
    }

    @Test
    public void NoBargainTreatsXizorAsShadaOnGuri() {
        var scn = GetScenario();
        var shada = scn.GetDSCard("shada");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, shada, scn.GetDSCard("fett"), scn.GetDSCard("guri"), scn.GetLSCard("solo"), scn.GetLSCard("wedge"));
        scn.AttachCardsTo(scn.GetLSCard("solo"), scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("fett")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(shada));
    }

    @Test
    public void NoBargainTreatsXizorAsShadaOnVirtualGuri() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("shada"), scn.GetDSCard("virtualGuri"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(scn.GetLSIconsOnLocation(site) + 1, scn.GetForceDrainTotal());
    }
}
