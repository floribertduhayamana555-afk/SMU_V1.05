package com.smu.league.feign.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum COUNTRIES {
	AFGHANISTAN ( "004", "Afghanistan" ), SOUTH_AFRICA ( "710", "South Africa" ), ALBANIA ( "008", "Albania" ),
    ALGERIA ( "012", "Algeria" ), GERMANY ( "276", "Germany" ), ANDORRA ( "020", "Andorra" ), ANGOLA ( "024", "Angola"
    ), ANTIGUA_AND_BARBUDA ( "028", "Antigua and Barbuda" ), SAUDI_ARABIA ( "682", "Saudi Arabia" ), ARGENTINA ( "032"
            , "Argentina" ), ARMENIA ( "051", "Armenia" ), AUSTRALIA ( "036", "Australia" ), AUSTRIA ( "040",
            "Austria" ), AZERBAIJAN ( "031", "Azerbaijan" ), BAHAMAS ( "044", "Bahamas" ), BAHRAIN ( "048",
            "Bahrain" ), BANGLADESH ( "050", "Bangladesh" ), BARBADOS ( "052", "Barbados" ), BELGIUM ( "056",
            "Belgium" ), BELIZE ( "084", "Belize" ), BENIN ( "204", "Benin" ), BHUTAN ( "064", "Bhutan" ), BELARUS (
                    "112", "Belarus" ), MYANMAR ( "104", "Myanmar" ), BOLIVIA ( "068", "Bolivia" ),
    BOSNIA_AND_HERZEGOVINA ( "070", "Bosnia and Herzegovina" ), BOTSWANA ( "072", "Botswana" ), BRAZIL ( "076",
            "Brazil" ), BRUNEI ( "096", "Brunei" ), BULGARIA ( "100", "Bulgaria" ), BURKINA_FASO ( "854", "Burkina Faso" ), BURUNDI ( "108", "Burundi" ), CAMBODIA ( "116", "Cambodia" ), CAMEROON ( "120", "Cameroon" ), CANADA ( "124", "Canada" ), CAPE_VERDE ( "132", "Cape Verde" ), CENTRAL_AFRICAN_REPUBLIC ( "140", "Central African Republic" ), CHILE ( "152", "Chile" ), CHINA ( "156", "China" ), CYPRUS ( "196", "Cyprus" ), COLOMBIA ( "170", "Colombia" ), COMOROS ( "174", "Comoros" ), REPUBLIC_OF_THE_CONGO ( "178", "Republic of the Congo" ), DEMOCRATIC_REPUBLIC_OF_THE_CONGO ( "180", "Democratic Republic of the Congo" ), NORTH_KOREA ( "408", "North Korea" ), SOUTH_KOREA ( "410", "South Korea" ), COSTA_RICA ( "188", "Costa Rica" ), IVORY_COAST ( "384", "Ivory Coast" ), CROATIA ( "191", "Croatia" ), CUBA ( "192", "Cuba" ), DENMARK ( "208", "Denmark" ), DJIBOUTI ( "262", "Djibouti" ), DOMINICA ( "212", "Dominica" ), EGYPT ( "818", "Egypt" ), UNITED_ARAB_EMIRATES ( "784", "United Arab Emirates" ), ECUADOR ( "218", "Ecuador" ), ERITREA ( "232", "Eritrea" ), SPAIN ( "724", "Spain" ), ESTONIA ( "233", "Estonia" ), ESWATINI ( "748", "Eswatini" ), UNITED_STATES ( "840", "United States" ), ETHIOPIA ( "231", "Ethiopia" ), FIJI ( "242", "Fiji" ), FINLAND ( "246", "Finland" ), FRANCE ( "250", "France" ), GABON ( "266", "Gabon" ), GAMBIA ( "270", "Gambia" ), GEORGIA ( "268", "Georgia" ), GHANA ( "288", "Ghana" ), GREECE ( "300", "Greece" ), GRENADA ( "308", "Grenada" ), GUATEMALA ( "320", "Guatemala" ), GUINEA ( "324", "Guinea" ), GUINEA_BISSAU ( "624", "Guinea-Bissau" ), EQUATORIAL_GUINEA ( "226", "Equatorial Guinea" ), GUYANA ( "328", "Guyana" ), HAITI ( "332", "Haiti" ), HONDURAS ( "340", "Honduras" ), HUNGARY ( "348", "Hungary" ), MARSHALL_ISLANDS ( "584", "Marshall Islands" ), SOLOMON_ISLANDS ( "090", "Solomon Islands" ), INDIA ( "356", "India" ), INDONESIA ( "360", "Indonesia" ), IRAQ ( "368", "Iraq" ), IRAN ( "364", "Iran" ), IRELAND ( "372", "Ireland" ), ICELAND ( "352", "Iceland" ), ISRAEL ( "376", "Israel" ), ITALY ( "380", "Italy" ), JAMAICA ( "388", "Jamaica" ), JAPAN ( "392", "Japan" ), JORDAN ( "400", "Jordan" ), KAZAKHSTAN ( "398", "Kazakhstan" ), KENYA ( "404", "Kenya" ), KYRGYZSTAN ( "417", "Kyrgyzstan" ), KIRIBATI ( "296", "Kiribati" ), KUWAIT ( "414", "Kuwait" ), LAOS ( "418", "Laos" ), LESOTHO ( "426", "Lesotho" ), LATVIA ( "428", "Latvia" ), LEBANON ( "422", "Lebanon" ), LIBERIA ( "430", "Liberia" ), LIBYA ( "434", "Libya" ), LIECHTENSTEIN ( "438", "Liechtenstein" ), LITHUANIA ( "440", "Lithuania" ), LUXEMBOURG ( "442", "Luxembourg" ), NORTH_MACEDONIA ( "807", "North Macedonia" ), MADAGASCAR ( "450", "Madagascar" ), MALAYSIA ( "458", "Malaysia" ), MALAWI ( "454", "Malawi" ), MALDIVES ( "462", "Maldives" ), MALI ( "466", "Mali" ), MALTA ( "470", "Malta" ), MOROCCO ( "504", "Morocco" ), MAURITIUS ( "480", "Mauritius" ), MAURITANIA ( "478", "Mauritania" ), MEXICO ( "484", "Mexico" ), MICRONESIA ( "583", "Micronesia" ), MOLDOVA ( "498", "Moldova" ), MONACO ( "492", "Monaco" ), MONGOLIA ( "496", "Mongolia" ), MONTENEGRO ( "499", "Montenegro" ), MOZAMBIQUE ( "508", "Mozambique" ), NAMIBIA ( "516", "Namibia" ), NAURU ( "520", "Nauru" ), NEPAL ( "524", "Nepal" ), NICARAGUA ( "558", "Nicaragua" ), NIGER ( "562", "Niger" ), NIGERIA ( "566", "Nigeria" ), NORWAY ( "578", "Norway" ), NEW_ZEALAND ( "554", "New Zealand" ), OMAN ( "512", "Oman" ), UGANDA ( "800", "Uganda" ), UZBEKISTAN ( "860", "Uzbekistan" ), PAKISTAN ( "586", "Pakistan" ), PALAU ( "585", "Palau" ), PALESTINE ( "275", "Palestine" ), PANAMA ( "591", "Panama" ), PAPUA_NEW_GUINEA ( "598", "Papua New Guinea" ), PARAGUAY ( "600", "Paraguay" ), NETHERLANDS ( "528", "Netherlands" ), PERU ( "604", "Peru" ), PHILIPPINES ( "608", "Philippines" ), POLAND ( "616", "Poland" ), PORTUGAL ( "620", "Portugal" ), QATAR ( "634", "Qatar" ), ROMANIA ( "642", "Romania" ), UNITED_KINGDOM ( "826", "United Kingdom" ), RUSSIA ( "643", "Russia" ), RWANDA ( "646", "Rwanda" ), SAINT_KITTS_AND_NEVIS ( "659", "Saint Kitts and Nevis" ), SAINT_LUCIA ( "662", "Saint Lucia" ), SAN_MARINO ( "674", "San Marino" ), SAINT_VINCENT_AND_THE_GRENADINES ( "670", "Saint Vincent and the Grenadines" ), EL_SALVADOR ( "222", "El Salvador" ), SAMOA ( "882", "Samoa" ), SAO_TOME_AND_PRINCIPE ( "678", "Sao Tome and Principe" ), SENEGAL ( "686", "Senegal" ), SERBIA ( "688", "Serbia" ), SEYCHELLES ( "690", "Seychelles" ), SIERRA_LEONE ( "694", "Sierra Leone" ), SINGAPORE ( "702", "Singapore" ), SLOVAKIA ( "703", "Slovakia" ), SLOVENIA ( "705", "Slovenia" ), SOMALIA ( "706", "Somalia" ), SUDAN ( "729", "Sudan" ), SOUTH_SUDAN ( "728", "South Sudan" ), SRI_LANKA ( "144", "Sri Lanka" ), SWEDEN ( "752", "Sweden" ), SWITZERLAND ( "756", "Switzerland" ), SURINAME ( "740", "Suriname" ), SYRIA ( "760", "Syria" ), TAJIKISTAN ( "762", "Tajikistan" ), TANZANIA ( "834", "Tanzania" ), CHAD ( "148", "Chad" ), CZECHIA ( "203", "Czechia" ), THAILAND ( "764", "Thailand" ), EAST_TIMOR ( "626", "East Timor" ), TOGO ( "768", "Togo" ), TONGA ( "776", "Tonga" ), TRINIDAD_AND_TOBAGO ( "780", "Trinidad and Tobago" ), TUNISIA ( "788", "Tunisia" ), TURKMENISTAN ( "795", "Turkmenistan" ), TURKEY ( "792", "Turkey" ), TUVALU ( "798", "Tuvalu" ), UKRAINE ( "804", "Ukraine" ), URUGUAY ( "858", "Uruguay" ), VANUATU ( "548", "Vanuatu" ), VATICAN ( "336", "Vatican City" ), VENEZUELA ( "862", "Venezuela" ), VIETNAM ( "704", "Vietnam" ), YEMEN ( "887", "Yemen" ), ZAMBIA ( "894", "Zambia" ), ZIMBABWE ( "716", "Zimbabwe" );

private static final Map<String, COUNTRIES> BY_CODE =
        Stream.of ( values ( ) ).collect ( Collectors.toUnmodifiableMap ( COUNTRIES::getNumeric, c -> c ) );
private final String numeric;
private final String country;

public static COUNTRIES fromCode (String code) {
	return BY_CODE.getOrDefault ( code, null );
}

public static String getNameByCode (String code) {
	for ( COUNTRIES status : values ( ) ) {
		if ( status.numeric.equals ( code ) ) {
			return status.name ();
		}
		
	}
	return code;
}
}