/*
 * Copyright 2006-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.ldap.core;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link LdapEntryIdentification}.
 *
 * @author spring-ldap contributors
 */
class LdapEntryIdentificationTests {

	private static LdapName ldapName(String dn) {
		try {
			return new LdapName(dn);
		}
		catch (InvalidNameException ex) {
			throw new RuntimeException(ex);
		}
	}

	@Test
	void equalsWithSameAbsoluteDnButDifferentRelativeDn() {
		LdapName absoluteDn = ldapName("uid=john,ou=People,dc=example,dc=com");
		LdapName relativeDn1 = ldapName("uid=john");
		LdapName relativeDn2 = ldapName("uid=john,ou=People");

		LdapEntryIdentification id1 = new LdapEntryIdentification(absoluteDn, relativeDn1);
		LdapEntryIdentification id2 = new LdapEntryIdentification(absoluteDn, relativeDn2);

		assertThat(id1).isEqualTo(id2);
	}

	@Test
	void equalsWithDifferentAbsoluteDn() {
		LdapName absoluteDn1 = ldapName("uid=john,ou=People,dc=example,dc=com");
		LdapName absoluteDn2 = ldapName("uid=jane,ou=People,dc=example,dc=com");
		LdapName relativeDn = ldapName("uid=john");

		LdapEntryIdentification id1 = new LdapEntryIdentification(absoluteDn1, relativeDn);
		LdapEntryIdentification id2 = new LdapEntryIdentification(absoluteDn2, relativeDn);

		assertThat(id1).isNotEqualTo(id2);
	}

	@Test
	void equalsWithSwappedDns() {
		LdapName dn1 = ldapName("uid=john,ou=People,dc=example,dc=com");
		LdapName dn2 = ldapName("uid=john");

		LdapEntryIdentification id1 = new LdapEntryIdentification(dn1, dn2);
		// absolute and relative are swapped between the two instances
		LdapEntryIdentification id2 = new LdapEntryIdentification(dn2, dn1);

		// Different absoluteDn means different identity, so not equal
		assertThat(id1).isNotEqualTo(id2);
	}

	@Test
	void hashCodeConsistentWithEquals() {
		LdapName absoluteDn = ldapName("uid=john,ou=People,dc=example,dc=com");
		LdapName relativeDn1 = ldapName("uid=john");
		LdapName relativeDn2 = ldapName("uid=john,ou=People");

		LdapEntryIdentification id1 = new LdapEntryIdentification(absoluteDn, relativeDn1);
		LdapEntryIdentification id2 = new LdapEntryIdentification(absoluteDn, relativeDn2);

		assertThat(id1).isEqualTo(id2);
		assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
	}

	@Test
	void equalsNull() {
		LdapEntryIdentification id = new LdapEntryIdentification(
				ldapName("uid=john,dc=example,dc=com"), ldapName("uid=john"));

		assertThat(id).isNotEqualTo(null);
	}

	@Test
	void equalsDifferentType() {
		LdapEntryIdentification id = new LdapEntryIdentification(
				ldapName("uid=john,dc=example,dc=com"), ldapName("uid=john"));

		assertThat(id).isNotEqualTo("uid=john,dc=example,dc=com");
	}

	@Test
	void equalsSameInstance() {
		LdapEntryIdentification id = new LdapEntryIdentification(
				ldapName("uid=john,dc=example,dc=com"), ldapName("uid=john"));

		assertThat(id).isEqualTo(id);
	}

	@SuppressWarnings("deprecation")
	@Test
	void deprecatedConstructorProducesConsistentEqualsWithLdapNameConstructor() {
		DistinguishedName absoluteDn = new DistinguishedName("uid=john,ou=People,dc=example,dc=com");
		DistinguishedName relativeDn = new DistinguishedName("uid=john");

		LdapEntryIdentification fromDeprecated = new LdapEntryIdentification(absoluteDn, relativeDn);

		LdapEntryIdentification fromLdapName = new LdapEntryIdentification(
				ldapName("uid=john,ou=People,dc=example,dc=com"), ldapName("uid=john"));

		assertThat(fromDeprecated).isEqualTo(fromLdapName);
		assertThat(fromDeprecated.hashCode()).isEqualTo(fromLdapName.hashCode());
	}

}
