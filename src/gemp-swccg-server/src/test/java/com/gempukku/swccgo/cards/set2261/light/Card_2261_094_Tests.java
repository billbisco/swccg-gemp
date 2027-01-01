package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Don't Underestimate Our Chances (V) original version of 1261_94. */
public class Card_2261_094_Tests {
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_94", "current", "1261_94")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IdentityAndVersionInfo() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_94", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "USED: Initiate a battle for free. STARTING: If Dantooine Base Operations on table, ▼ Operations Center, Dantooine Engineering Corps, and up to two Effects which deploy on table (or your side of table), are always [Immune to Alter], and have no deploy cost. Place this Interrupt in Lost Pile.");
    }

    private VirtualTableScenario GetBattleScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chances", "2261_94");
                    put("luke", "1_19");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void DontUnderestimateOurChancesInitiatesABattleForFree() {
        var scn = GetBattleScenario();
        var chances = scn.GetLSCard("chances");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(chances);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.BATTLE);

        assertFalse(scn.LSCanInitiateBattle(site));
        assertTrue(scn.LSCardPlayAvailable(chances, "Initiate a battle for free"));
        scn.LSPlayCard(chances, "Initiate a battle for free");
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        assertTrue(scn.IsActiveBattle());
        assertEquals(site, scn.GetBattleLocation());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void DontUnderestimateOurChancesDoesNotUseForceYouHave() {
        var scn = GetBattleScenario();
        var chances = scn.GetLSCard("chances");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(chances);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(chances, "Initiate a battle for free");
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void DontUnderestimateOurChancesMayNotBePlayedWhereNoBattleIsPossible() {
        var scn = GetBattleScenario();
        var chances = scn.GetLSCard("chances");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(chances);
        scn.SkipToLSTurn(Phase.BATTLE);

        assertFalse(scn.LSCardPlayAvailable(chances));
    }

    @Test
    public void DontUnderestimateOurChancesMayNotInitiateABattleOutsideYourBattlePhase() {
        var scn = GetBattleScenario();
        var chances = scn.GetLSCard("chances");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(chances);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(chances));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(chances));
    }

    private static final StartingSetup DantooineBaseOperations = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_135");
                put("dantooine", "1_122");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    /** Starts the game with the given card as Light Side's Starting Interrupt. */
    private static StartingSetup playStartingInterrupt(String card) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSExpectDecision("Choose starting interrupt");
                scn.LSChooseCard(scn.GetLSCard(card));
                scn.PassAllResponses();
            }
        };
    }

    private VirtualTableScenario GetStartingScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chances", "2261_94");
                    put("center", "601_257");
                    put("corps", "601_255");
                    put("flaps", "1261_82");
                    put("chasm", "5_19");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                DantooineBaseOperations,
                StartingSetup.DefaultDSGroundLocation,
                playStartingInterrupt("chances"),
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DontUnderestimateOurChancesStartsWithOperationsCenterEngineeringCorpsAndUpToTwoEffects() {
        var scn = GetStartingScenario();

        scn.StartGame();
        scn.LSExpectDecision("Choose card to deploy from Reserve Deck");
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("flaps"));
        scn.LSChooseCard(scn.GetLSCard("chasm"));

        assertInZone(Zone.LOCATIONS, scn.GetLSCard("dantooine"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("center"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("corps"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("flaps"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("chasm"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("chances"));
    }

    @Test
    public void DontUnderestimateOurChancesStatsIconsAndKeywordsAreCorrect() {
        var scn = GetBattleScenario();
        var card = scn.GetLSCard("chances").getBlueprint();

        assertEquals("Don't Underestimate Our Chances", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_6);
        }});
    }

}
