package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_050_Tests {
    private static final StartingSetup LS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("rise"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("family", "217_50");
                    put("rise", "217_51"); // The Rise Of Skywalker
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight ([Set 16])
                    put("anakin0", "200_2"); // Anakin Skywalker, Padawan Learner ([Set 0], ability 5)
                    put("obiwanI", "13_33"); // Obi-Wan Kenobi, Jedi Knight ([Episode I])
                    put("obiwan", "1_21");
                    put("obiwan1", "201_4"); // Obi-Wan Kenobi ([Set 1])
                    put("luke", "1_19");
                    put("lukeJedi", "9_24");
                    put("lukeLast", "210_20"); // Luke Skywalker, The Last Jedi ([Episode VII])
                    put("rey", "204_9");
                    put("yoda", "13_48");
                    put("kiAdi", "12_10");
                    put("han", "1_11");
                    put("chambers", "14_49"); // Naboo: Boss Nass' Chambers
                    put("swamp", "12_80");
                    put("dunes", "1_130");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("blaster", "1_152");
                    put("saddle", "210_1");
                    put("naboo", "12_78");
                    put("chewie", "2_3");
                    put("lost1", "1_72");
                    put("lost2", "1_74");
                }},
                new HashMap<>() {{
                    put("sidious", "14_78");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("levitation", "5_160"); // Weapon Levitation
                }},
                30, 30, StartingSetup.LSStartingLocation("217_34"), StartingSetup.DefaultDSGroundLocation,
                LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start(String choice) {
        var scn = GetScenario();
        scn.StartGame();
        for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); i++) {
            if (scn.LSChoiceAvailable(choice)) scn.LSChoose(choice);
            else scn.PlayerPass(scn.GetDecidingPlayer());

        }
        return scn;
    }

    private static final String MY_FATHER_HAS_IT = "My Father Has It";
    private static final String I_HAVE_IT = "I Have It";
    private static final String YOU_HAVE_THAT_POWER_TOO = "You Have That Power, Too";

    @Test
    public void TheForceIsStrongInMyFamilyStatsAreCorrect() {
        /**
         * Title: The Force Is Strong In My Family
         * Side: Light
         * Type: Epic Event
         * Destiny: 0
         * Icons: Skywalker, Episode I, Death Star II, Episode VII, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("family").getBlueprint();
        assertEquals("The Force Is Strong In My Family", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.SKYWALKER);
            add(Icon.EPISODE_I);
            add(Icon.DEATH_STAR_II);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void MayDeploy(String choice, List<String> allowed, List<String> prohibited) {
        var scn = Start(choice);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("family"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("anakin"), scn.GetLSCard("anakin0"), scn.GetLSCard("obiwanI"), scn.GetLSCard("obiwan"), scn.GetLSCard("obiwan1"),
                scn.GetLSCard("lukeJedi"), scn.GetLSCard("lukeLast"), scn.GetLSCard("rey"), scn.GetLSCard("kiAdi"), scn.GetLSCard("han"), scn.GetLSCard("saddle"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(15);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("saddle"));
        scn.PassAllResponses();
        scn.DSPass();
        for (String name : allowed) assertTrue(scn.LSDeployAvailable(scn.GetLSCard(name)));
        for (String name : prohibited) assertFalse(scn.LSDeployAvailable(scn.GetLSCard(name)));
    }

    @Test
    public void TheForceIsStrongInMyFamilyMyFatherHasItAllowsAnakinAndEpisodeIObiWan() {
        MayDeploy(MY_FATHER_HAS_IT, List.of("anakin", "obiwanI", "han", "rey"), List.of("obiwan", "obiwan1", "lukeJedi", "lukeLast", "kiAdi"));
    }

    @Test
    public void TheForceIsStrongInMyFamilyIHaveItAllowsLukeAndSetOneObiWan() {
        MayDeploy(I_HAVE_IT, List.of("lukeJedi", "lukeLast", "obiwan1", "han", "rey"), List.of("obiwan", "obiwanI", "anakin", "kiAdi"));
    }

    @Test
    public void TheForceIsStrongInMyFamilyYouHaveThatPowerTooAllowsReyAndEpisodeVIILuke() {
        MayDeploy(YOU_HAVE_THAT_POWER_TOO, List.of("rey", "lukeLast", "han"), List.of("lukeJedi", "obiwan", "obiwan1", "obiwanI", "anakin", "kiAdi"));
    }

    @Test
    public void TheForceIsStrongInMyFamilyYouMayDeployYodaButNotBossNassChambers() {
        var scn = Start(I_HAVE_IT);
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLSHand(scn.GetLSCard("yoda"), scn.GetLSCard("chambers"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("yoda")));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("chambers")));
        scn.MoveOutOfPlay(scn.GetLSCard("family"));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("chambers")));
    }

    @Test
    public void TheForceIsStrongInMyFamilySetSixteenAnakinIsDeployMinusOne() {
        var scn = GetScenario();
        assertEquals(8, scn.GetDeployCost(scn.GetLSCard("anakin")));
        scn = Start(MY_FATHER_HAS_IT);
        assertEquals(7, scn.GetDeployCost(scn.GetLSCard("anakin")));
        assertEquals(5, scn.GetDeployCost(scn.GetLSCard("anakin0")));
    }

    @Test
    public void TheForceIsStrongInMyFamilyAddsOneToYourTotalForceGeneration() {
        var scn = Start(MY_FATHER_HAS_IT);
        float you = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS);
        float opponent = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS);
        scn.MoveOutOfPlay(scn.GetLSCard("family"));
        assertEquals(you - 1, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS), scn.epsilon);
        assertEquals(opponent, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS), scn.epsilon);
    }

    private boolean RetrieveOfferedInBattle(String fighter, boolean opponentInitiates) {
        var scn = Start(I_HAVE_IT);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard(fighter), scn.GetDSCard("st1"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        if (opponentInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetLSCard("dunes"));
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetLSCard("dunes"));
        }
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().contains("ptional"); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("family"), "Retrieve 1 Force")) {
                scn.LSUseCardAction(scn.GetLSCard("family"), "Retrieve 1 Force");
                scn.PassAllResponses();
                assertEquals(1, scn.GetLSLostPileCount());
                return true;
            }
            Step(scn);
        }
        assertEquals(2, scn.GetLSLostPileCount());
        return false;
    }

    @Test
    public void TheForceIsStrongInMyFamilyRetrievesWhenYouInitiateBattleInvolvingSkywalker() {
        assertTrue(RetrieveOfferedInBattle("luke", false));
        assertFalse(RetrieveOfferedInBattle("han", false));
        assertFalse(RetrieveOfferedInBattle("luke", true));
    }

    private boolean RetrieveOfferedWhenLost(String lost) {
        var scn = Start(I_HAVE_IT);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard(lost), scn.GetLSCard("obiwan"), scn.GetLSCard("han"), scn.GetLSCard("chewie"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("dunes"));
        for (int i = 0; i < 40 && !scn.AwaitingDSBattleDamagePayment(); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard(lost));
        boolean offered = false;
        for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) {
            offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("family"), "Retrieve 1 Force");
            Step(scn);
        }
        assertInZone(Zone.LOST_PILE, scn.GetDSCard(lost));
        return offered;
    }

    @Test
    public void TheForceIsStrongInMyFamilyRetrievesWhenOpponentsSidiousIsLost() {
        assertTrue(RetrieveOfferedWhenLost("sidious"));
        assertFalse(RetrieveOfferedWhenLost("vader"));
    }

    private boolean CanLevitate(String holder, String weapon) {
        var scn = Start(I_HAVE_IT);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard(holder), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(holder), scn.GetLSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("dunes"));
        for (int i = 0; i < 6; i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("levitation"), "teal")) return true;
            if (!scn.GetCurrentDecision().getText().contains("ptional")) return false;
            Step(scn);
        }
        return false;
    }

    @Test
    public void TheForceIsStrongInMyFamilyYourLightsabersMayNotBeStolen() {
        assertFalse(CanLevitate("luke", "saber"));
        assertTrue(CanLevitate("luke", "blaster"));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
