package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("kabe", "1_14");
                }},
                new HashMap<>() {{
                    put("saber", "208_59");
                    put("vader", "1_168");
                    put("warrior", "1_194");
                    put("blaster", "1_317");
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
    public void DarthVadersLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Darth Vader's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void DarthVadersLightsaberDeploysOnlyOnVader() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var warrior = scn.GetDSCard("warrior");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, warrior);
        scn.MoveCardsToDSHand(saber);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(saber);
        assertTrue(scn.DSHasCardChoiceNotAvailable(warrior));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, saber));
    }

    @Test
    public void DarthVadersLightsaberMayNotBeStolen() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var warrior = scn.GetDSCard("warrior");
        var blaster = scn.GetDSCard("blaster");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, warrior, kabe);
        scn.AttachCardsTo(vader, saber);
        scn.AttachCardsTo(warrior, blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(kabe);
        assertTrue(scn.LSHasCardChoiceAvailable(blaster));
        assertTrue(scn.LSHasCardChoiceNotAvailable(saber));
    }

    private PhysicalCardImpl FireAtLuke(int destiny1, int destiny2) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), luke);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny1);
        scn.PrepareDSDestiny(destiny2);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(luke.isHit() ? 0 : 7, scn.GetForfeit(luke));
        return luke;
    }

    @Test
    public void DarthVadersLightsaberHitsAndMakesForfeitZeroWhenTwoDestinyExceedDefenseValue() {
        //Luke's defense value is his ability of 4
        assertTrue(FireAtLuke(2, 3).isHit());
        assertFalse(FireAtLuke(2, 2).isHit());
    }

    @Test
    public void DarthVadersLightsaberMayBeThrownToAddADestinyToAttrition() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetDSCard("saber");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, luke);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DSUseCardAction(saber, "'Throw'");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, saber);
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.gameState(), scn.DS, false, false));
    }
}
