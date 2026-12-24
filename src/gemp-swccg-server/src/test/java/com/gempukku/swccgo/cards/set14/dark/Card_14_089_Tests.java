package com.gempukku.swccgo.cards.set14.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** SSA-1015 */
public class Card_14_089_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("han", "1_11"); // Han Solo
                    put("obi", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                }},
                new HashMap<>() {{
                    put("card", "14_89"); // SSA-1015
                    put("droid", "12_118"); // Security Battle Droid
                    put("droid2", "12_118"); // Security Battle Droid
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SSA1015StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("SSA-1015", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getArmor(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PRESENCE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SECURITY_BATTLE_DROID);
        }});
        scn.BlueprintModelTypeCheck(card, java.util.List.of(com.gempukku.swccgo.common.ModelType.BATTLE));
    }

    @Test
    public void SSA1015YourOtherBattleDroidsPresentArePowerPlusOneWithOpponentsJedi() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var ssa = scn.GetDSCard("card");
        var droid = scn.GetDSCard("droid");
        var elsewhere = scn.GetDSCard("droid2");
        scn.StartGame();
        scn.MoveCardsToLocation(site, ssa, droid, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), elsewhere);
        int power = scn.GetPower(droid);
        assertEquals(2, scn.GetPower(ssa));
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"));
        assertEquals(power + 1, scn.GetPower(droid));
        assertEquals(2, scn.GetPower(ssa));
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader")));
        assertEquals(power, scn.GetPower(elsewhere));
    }

    /** The Force used to deploy this character to this site while SSA-1015 is at Marketplace. */
    private int GetForceUsed(String character, boolean sameSite) {
        var scn = GetScenario();
        var site = sameSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard(character));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SSA1015OpponentsJediDeployPlusFourToSameSite() {
        assertEquals(7 + 4, GetForceUsed("obi", true));
        assertEquals(7, GetForceUsed("obi", false));
        assertEquals(3, GetForceUsed("han", true));
    }

    private int GetBattleDestinies(String companion) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard(companion), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void SSA1015DrawsOneBattleDestinyWithAnotherBattleDroidIfUnableToOtherwise() {
        assertEquals(1, GetBattleDestinies("droid"));
        assertEquals(0, GetBattleDestinies("trooper"));
        assertEquals(1, GetBattleDestinies("vader")); // Vader's ability, not cumulative
    }
}
