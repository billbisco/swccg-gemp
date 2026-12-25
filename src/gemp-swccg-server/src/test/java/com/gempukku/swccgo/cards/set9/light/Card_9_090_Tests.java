package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_9_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_90");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("test1", "4_77");
                    put("jungle", "4_86");
                    put("yoda", "4_2");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("bike", "8_169");
                    put("speeder", "1_310");
                    put("scout", "8_96");
                    put("creature", "7_317");
                }},
                60, 60,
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
    public void LukesLightsaberStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's Lightsaber", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKES_LIGHTSABER);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void LukesLightsaberDeploysOnlyOnLukeAndAddsOneToDefenseValue() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, luke, rebel);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int defense = scn.GetDefense(luke);
        scn.LSDeployCard(card);
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, card));
        assertEquals(defense + 1, scn.GetDefense(luke));
    }

    @Test
    public void LukesLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, luke);
        scn.AttachCardsTo(luke, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(lsite);
        scn.DSPass();
        scn.LSUseCardAction(card, "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(scn.GetDSIconsOnLocation(lsite) + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void LukesLightsaberForceDrainBonusMayBeDeclined() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, luke);
        scn.AttachCardsTo(luke, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(lsite);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(card));
        scn.PassAllResponses();
        assertEquals(scn.GetDSIconsOnLocation(lsite), scn.GetForceDrainTotal());
    }

    private void swing(VirtualTableScenario scn, int first, int second) {
        var lsite = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var bike = scn.GetDSCard("bike");
        var speeder = scn.GetDSCard("speeder");
        var scout = scn.GetDSCard("scout");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, luke, vader, bike, speeder);
        scn.BoardAsPilot(bike, scout);
        scn.AttachCardsTo(luke, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(lsite);
        scn.PassBattleStartResponses();
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(first);
        scn.PrepareLSDestiny(second);
        scn.LSUseCardAction(card, "Fire");
    }

    @Test
    public void LukesLightsaberHitsAndZeroesForfeitWhenTwoDestinyExceedDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        swing(scn, 4, 3); //Vader's defense value is 6
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(vader.isHit());
        assertEquals(0, scn.GetForfeit(vader));
    }

    @Test
    public void LukesLightsaberMissesWhenTwoDestinyOnlyEqualDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        swing(scn, 3, 3);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertFalse(vader.isHit());
        assertEquals(8, scn.GetForfeit(vader));
    }

    @Test
    public void LukesLightsaberMayTargetASpeederBikeButNotAnotherVehicle() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var bike = scn.GetDSCard("bike");
        var speeder = scn.GetDSCard("speeder");

        swing(scn, 3, 3);
        assertTrue(scn.LSHasCardChoicesAvailable(vader, bike));
        assertFalse(scn.LSHasCardChoiceAvailable(speeder));
        scn.LSChooseCard(bike);
        scn.PassAllResponses();
        assertTrue(bike.isHit());
    }

    @Test
    public void LukesLightsaberAddsOneToTrainingDestiny() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var card = scn.GetLSCard("card");
        var test1 = scn.GetLSCard("test1");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, yoda, luke);
        scn.AttachCardsTo(luke, card);
        scn.MoveCardsToLSHand(test1);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(test1);
        scn.LSChooseCard(jungle);
        scn.LSChooseCard(yoda);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7); //7 + 1 (Yoda) + ability 4 is only 12 without the lightsaber
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, test1.getJediTestStatus());
    }
}
