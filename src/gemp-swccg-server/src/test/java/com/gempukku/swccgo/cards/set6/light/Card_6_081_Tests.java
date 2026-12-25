package com.gempukku.swccgo.cards.set6.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "6_81");
                    put("shuda", "6_54");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("scum", "6_149");
                    put("jabba", "6_109");
                    put("bossk", "4_92");
                    put("trooper_ds", "1_194");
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
    public void AudienceChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chamber").getBlueprint();

        assertEquals("Jabba's Palace: Audience Chamber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("If you control, Scum And Villainy is canceled. May deploy Bo Shuda from Reserve Deck; reshuffle.", card.getLocationLightSideGameText());
        assertEquals("Your alien leaders here are immune to attrition.", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
    }

    @Test
    public void AudienceChamberCancelsScumAndVillainyOnlyWhileLightSideControls() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var luke = scn.GetLSCard("luke");
        var scum = scn.GetDSCard("scum");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToLocation(chamber, luke, bossk);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(chamber, scum));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.LOST_PILE, scum);
    }

    @Test
    public void AudienceChamberDeploysBoShudaFromReserveDeck() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var shuda = scn.GetLSCard("shuda");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToBottomOfLSReserveDeck(shuda);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(chamber, "Bo Shuda");
        scn.LSChooseCard(shuda);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chamber, shuda));
    }

    @Test
    public void AudienceChamberMakesDarkSideAlienLeadersHereImmuneToAttrition() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var jabba = scn.GetDSCard("jabba");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, bossk);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba);
        assertFalse(scn.IsImmuneToAttrition(jabba));
        scn.MoveCardsToLocation(chamber, jabba);
        assertTrue(scn.IsImmuneToAttrition(jabba));
        assertFalse(scn.IsImmuneToAttrition(bossk));
    }
}
