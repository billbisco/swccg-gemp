package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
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

public class Card_1_064_Tests {
    /**
     * Sai'torr Kal Fas (1_64) is an unrestricted Effect. Deployed on a warrior it is power +1.
     * That bonus does not say Cumulatively, so extra copies still add only 1.
     */
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("skf1", "1_64");
                    put("skf2", "1_64");
                    put("skf3", "1_64");
                    put("skf4", "1_64");
                    put("tech", "2_19");
                    put("droid", "1_5");
                    put("blaster", "1_152");
                    put("other", "1_61");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234");
                    put("enemy", "1_169");
                }},
                10,
                10,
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
    public void SaitorrKalFasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("skf1").getBlueprint();
        
        assertEquals("Sai'torr Kal Fas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /**
     * Luke Skywalker (1_19) is a Light warrior with printed power 3.
     * Four copies of Sai'torr Kal Fas (1_64) on him still add only 1 power, not 4.
     * AttachCardsTo resets play option, so option 2 (Deploy on warrior) is set after attach.
     */
    @Test
    public void SaitorrKalFasWarriorPowerBonusDoesNotStackFromFourCopies() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var skf1 = scn.GetLSCard("skf1");
        var skf2 = scn.GetLSCard("skf2");
        var skf3 = scn.GetLSCard("skf3");
        var skf4 = scn.GetLSCard("skf4");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);

        scn.AttachCardsTo(luke, skf1, skf2, skf3, skf4);
        skf1.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);
        skf2.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);
        skf3.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);
        skf4.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);

        scn.SkipToPhase(Phase.CONTROL);

        // Luke printed power 3, plus 1 from Sai'torr Kal Fas, not plus 4 from four copies
        assertEquals(4, scn.GetPower(luke));
    }

    @Test
    public void SaitorrKalFasGivesYourNonWarriorCharacterWarriorSkill() {
        var scn = GetScenario();
        //test1: before, your non-warrior cannot carry a blaster
        //test2: deployed, that character has the warrior icon and may carry a blaster
        //test3: that character's power does not change
        //test4: it can not be deployed there a second time as if on a non-warrior

        var skf1 = scn.GetLSCard("skf1");
        var skf2 = scn.GetLSCard("skf2");
        var tech = scn.GetLSCard("tech");
        var blaster = scn.GetLSCard("blaster");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skf1, skf2, blaster);
        scn.MoveCardsToLocation(site, tech);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(blaster)); //test1
        assertFalse(scn.LSCardPlayAvailable(skf1, "Deploy on warrior"));
        scn.LSPlayCard(skf1, "Deploy on non-warrior");
        scn.LSChooseCard(tech);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(tech, skf1));
        assertEquals(1, scn.GetIconCount(tech, Icon.WARRIOR)); //test2
        assertEquals(1, scn.GetPower(tech)); //test3

        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(skf2, "Deploy on non-warrior")); //test4
        scn.LSDeployCard(blaster);
        scn.LSChooseCard(tech);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tech, blaster)); //test2
    }

    @Test
    public void SaitorrKalFasGivesYourWarriorOnePower() {
        var scn = GetScenario();

        var skf1 = scn.GetLSCard("skf1");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skf1);
        scn.MoveCardsToLocation(site, luke);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3, scn.GetPower(luke));
        assertFalse(scn.LSCardPlayAvailable(skf1, "Deploy on non-warrior"));
        scn.LSPlayCard(skf1, "Deploy on warrior");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(luke, skf1));
        assertEquals(4, scn.GetPower(luke));
        assertEquals(1, scn.GetIconCount(luke, Icon.WARRIOR));
    }

    @Test
    public void SaitorrKalFasMayNotDeployOnADroidOrAnOpponentsCharacter() {
        var scn = GetScenario();

        var skf1 = scn.GetLSCard("skf1");
        var droid = scn.GetLSCard("droid");
        var vader = scn.GetDSCard("vader");
        var enemy = scn.GetDSCard("enemy");
        var tech = scn.GetLSCard("tech");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skf1);
        scn.MoveCardsToLocation(site, droid, vader, enemy);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(skf1));

        scn.MoveCardsToLocation(site, tech);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(skf1, "Deploy on non-warrior");
        assertTrue(scn.LSHasCardChoiceAvailable(tech));
        assertTrue(scn.LSHasCardChoicesNotAvailable(droid, vader, enemy));
    }

    @Test
    public void SaitorrKalFasIsImmuneToAlter() {
        var scn = GetScenario();

        var skf1 = scn.GetLSCard("skf1");
        var other = scn.GetLSCard("other");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(skf1);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(site, luke, vader);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(skf1, "Deploy on warrior");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(scn.DSCardPlayAvailable(alter));

        scn.MoveCardsToDSSideOfTable(other);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(other));
        assertTrue(scn.DSHasCardChoiceNotAvailable(skf1));
    }
}
