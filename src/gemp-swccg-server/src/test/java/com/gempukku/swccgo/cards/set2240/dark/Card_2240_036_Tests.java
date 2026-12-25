package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original There Is No Try & Oppressive Enforcement (V) (Virtual Block 4 sheet, Dec 2009), a version of 1240_36. */
public class Card_2240_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("try", "2240_36");
                    put("room", "1240_51");
                    put("emperor", "9_109");
                    put("evax", "1240_12");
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
    public void ThereIsNoTryStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("try").getBlueprint();

        assertEquals("There Is No Try & Oppressive Enforcement", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_II);
            add(Icon.LEGACY_BLOCK_4);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.getGameText().startsWith("Deploy on Conference Room."));
        assertTrue(card.getGameText().contains("(Immune to Alter.)"));
    }

    @Test
    public void ThereIsNoTryMakesEmperorACouncilMemberWithInfluencePlusOne() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var emperor = scn.GetDSCard("emperor");
        var evax = scn.GetDSCard("evax");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.MoveCardsToLocation(room, emperor, evax);

        assertTrue(scn.HasKeyword(emperor, Keyword.IMPERIAL_COUNCIL_MEMBER));
        assertTrue(scn.HasKeyword(evax, Keyword.IMPERIAL_COUNCIL_MEMBER));
        assertEquals(1, scn.game().getModifiersQuerying().getInfluence(scn.gameState(), emperor), scn.epsilon);
        assertEquals(3, scn.GetIconCount(room, Icon.DARK_FORCE));
    }

    @Test
    public void ThereIsNoTryDeploysOnlyOnConferenceRoom() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var market = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(effect));
        scn.DSPlayCard(effect);
        assertTrue(scn.DSHasCardChoiceAvailable(room));
        assertFalse(scn.DSHasCardChoiceAvailable(market));
        scn.DSChooseCard(room);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(room, effect));
    }

    @Test
    public void ThereIsNoTryCancelsRevolutionBeingPlayed() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var revolution = scn.GetLSCard("revolution");
        var market = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(revolution));
        scn.LSPlayCard(revolution);
        scn.LSChooseCard(market);
        scn.PassAllResponses();
        assertTrue(revolution.getZone() == com.gempukku.swccgo.common.Zone.LOST_PILE
                || revolution.getZone() == com.gempukku.swccgo.common.Zone.TOP_OF_LOST_PILE);
    }

    @Test
    public void ThereIsNoTryCancelsRevolutionOnTable() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var revolution = scn.GetLSCard("revolution");
        var market = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(market, revolution);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        scn.DSPlayCard(effect);
        scn.DSChooseCard(room);
        scn.PassAllResponses();
        assertTrue(revolution.getZone() == com.gempukku.swccgo.common.Zone.LOST_PILE
                || revolution.getZone() == com.gempukku.swccgo.common.Zone.TOP_OF_LOST_PILE);
    }

    @Test
    public void ThereIsNoTryBansAliensExceptBountyHuntersAndMaraJadeAndBansEpisodeI() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var garindan = scn.GetDSCard("garindan");
        var bossk = scn.GetDSCard("bossk");
        var mara = scn.GetDSCard("mara");
        var aks = scn.GetDSCard("aks");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.MoveCardsToDSHand(garindan, bossk, mara, aks);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(garindan));
        assertTrue(scn.DSCardPlayAvailable(bossk));
        assertTrue(scn.DSCardPlayAvailable(mara));
        assertFalse(scn.DSCardPlayAvailable(aks));
    }

    @Test
    public void ThereIsNoTryMakesYourAdmiralsCouncilMembersNotOpponents() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var motti = scn.GetDSCard("motti");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.MoveCardsToLocation(room, motti, luke);
        scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.KeywordModifier(luke, Keyword.ADMIRAL));
        assertTrue(scn.HasKeyword(motti, Keyword.IMPERIAL_COUNCIL_MEMBER));
        assertEquals(1, scn.game().getModifiersQuerying().getInfluence(scn.gameState(), motti), scn.epsilon);
        assertFalse(scn.HasKeyword(luke, Keyword.IMPERIAL_COUNCIL_MEMBER));
    }

    @Test
    public void ThereIsNoTryDeploysPoliticalEffectFromReserveOncePerTurn() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var blown = scn.GetDSCard("blown");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.MoveCardsToTopOfDSReserveDeck(blown);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertTrue(scn.DSCardActionAvailable(effect, "Deploy Laser Gate or Political Effect"));
        scn.DSUseCardAction(effect, "Deploy Laser Gate or Political Effect");
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(blown);
        scn.PassAllResponses();
        assertTrue(blown.getZone() == com.gempukku.swccgo.common.Zone.SIDE_OF_TABLE
                || blown.getZone() == com.gempukku.swccgo.common.Zone.AT_LOCATION);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(effect, "Deploy Laser Gate or Political Effect"));
    }

    @Test
    public void ThereIsNoTryDeploysStackedCardFromChosenPoliticalEffect() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var blown = scn.GetDSCard("blown");
        var crush = scn.GetDSCard("crush");
        var evax = scn.GetDSCard("evax");
        var yularen = scn.GetDSCard("yularen");
        var market = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.MoveCardsToDSSideOfTable(blown, crush);
        scn.StackCardsOn(blown, evax);
        scn.StackCardsOn(crush, yularen);
        scn.SkipToDSTurn(com.gempukku.swccgo.common.Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(effect, "Deploy a card stacked"));
        scn.DSUseCardAction(effect, "Deploy a card stacked");
        assertTrue(scn.DSHasCardChoiceAvailable(blown));
        assertTrue(scn.DSHasCardChoiceAvailable(crush));
        scn.DSChooseCard(crush);
        scn.PassAllResponses();
        scn.DSChooseCard(market);
        scn.PassAllResponses();
        assertAtLocation(market, yularen);
    }

    @Test
    public void ThereIsNoTryPlacesCanceledPoliticalEffectInUsedPile() {
        var scn = GetPlayScenario();
        var effect = scn.GetDSCard("try");
        var room = scn.GetDSCard("room");
        var blown = scn.GetDSCard("blown");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.AttachCardsTo(room, effect);
        scn.MoveCardsToDSSideOfTable(blown);
        scn.MoveCardsToLocation(room, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(com.gempukku.swccgo.common.Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertTrue(scn.LSCardActionAvailable(alter));
        scn.LSUseCardAction(alter);
        scn.LSChooseCard(blown);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(blown.getZone() == com.gempukku.swccgo.common.Zone.USED_PILE
                || blown.getZone() == com.gempukku.swccgo.common.Zone.TOP_OF_USED_PILE);
    }

    private VirtualTableScenario GetPlayScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62");
                    put("alter", "12_054");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("try", "2240_36");
                    put("room", "1240_51");
                    put("emperor", "9_109");
                    put("evax", "1240_12");
                    put("yularen", "1240_4");
                    put("motti", "1_164");
                    put("blown", "1240_21");
                    put("crush", "1240_22");
                    put("garindan", "1_177");
                    put("bossk", "4_092");
                    put("mara", "110_10");
                    put("aks", "12_097");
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

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2240_36");
                    put("current", "1240_36");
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
    public void ThereIsNoTryAndOppressiveEnforcementIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Deploy on Conference Room. Revolution is canceled. You may not deploy aliens (except bounty hunters and Mara Jade) or [Episode I] cards. Emperor and your admirals, generals, and moffs are Imperial Council Members and influence +1. While present, each Imperial Council Member adds one [Dark Side Force]. Once per turn, may use 1 Force to deploy one Laser Gate or a Political Effect from Reserve Deck; reshuffle. Your cards may deploy to table from Political Effects. May place your canceled Political Effect in Used Pile. (Immune to Alter.)",
                "1240_36", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 10, 19));
    }

    @Test
    public void ThereIsNoTryAndOppressiveEnforcementAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
