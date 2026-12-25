package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("onlyjedi", "221_68");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("rebel", "1_28");
                    put("blaster", "1_152");
                    put("naboo", "12_94");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("levitation", "5_160");
                    put("legion", "8_116");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void OnlyJediCarryThatWeaponStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("onlyjedi").getBlueprint();

        assertEquals("Only Jedi Carry That Weapon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario OpponentStealsWeaponOf(String character, String weapon, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("onlyjedi"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard(character));
        scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("levitation"));
        scn.DSChooseCard(scn.GetLSCard(weapon));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OnlyJediCarryThatWeaponStealingFailsAndCardIsPlacedOutOfPlayUnlessDestinyPlusOneExceedsAbility() {
        //test1: 3 + 1 does not exceed Luke's ability of 4; test2: stealing card out of play
        var scn = OpponentStealsWeaponOf("luke", "saber", 3);
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var levitation = scn.GetDSCard("levitation");
        assertTrue(scn.IsAttachedTo(luke, saber)); //test1
        assertInZone(Zone.OUT_OF_PLAY, levitation); //test2
    }

    @Test
    public void OnlyJediCarryThatWeaponStealingSucceedsIfDestinyPlusOneExceedsAbility() {
        var scn = OpponentStealsWeaponOf("luke", "saber", 4);
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var levitation = scn.GetDSCard("levitation");
        assertTrue(scn.IsAttachedTo(vader, saber));
        assertInZone(Zone.LOST_PILE, levitation);
    }

    @Test
    public void OnlyJediCarryThatWeaponEpisodeOneBlastersAreImmuneToAnEntireLegionOfMyBestTroops() {
        var scn = GetScenario();
        var onlyjedi = scn.GetLSCard("onlyjedi");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var blaster = scn.GetLSCard("blaster");
        var naboo = scn.GetLSCard("naboo");
        var legion = scn.GetDSCard("legion");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(onlyjedi);
        var modifiers = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(dsSite, luke, rebel);
        scn.AttachCardsTo(luke, naboo);
        scn.AttachCardsTo(rebel, blaster);
        assertTrue(modifiers.isImmuneToCardTitle(scn.gameState(), naboo, legion.getTitle()));
        assertFalse(modifiers.isImmuneToCardTitle(scn.gameState(), blaster, legion.getTitle()));
    }
}
